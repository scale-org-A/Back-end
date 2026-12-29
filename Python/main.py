import os
import asyncio
import uuid
import boto3
import httpx

import redis.asyncio as aioredis
import audioProcessing
from dotenv import load_dotenv

load_dotenv()

# 환경 변수 및 상수 설정
SPRING_SERVER_RESULT_URL = os.getenv("SPRING_SERVER_RESULT_URL")
AWS_ACCESS_KEY = os.getenv("AWS_ACCESS_KEY")
AWS_SECRET_KEY = os.getenv("AWS_SECRET_KEY")
STREAM_NAME = os.getenv("STREAM_NAME", "andante_stream")
CONSUMER_GROUP_NAME = os.getenv("CONSUMER_GROUP_NAME", "andante_similarity_calculator")
CONSUMER_NAME = os.getenv("CONSUMER_NAME", str(uuid.uuid4()))
REDIS_HOST = os.getenv("REDIS_HOST", "localhost")
REDIS_PORT = os.getenv("REDIS_PORT", "6379")

# S3 클라이언트 생성 (필요 시 사용)
client_s3 = boto3.client(
    's3',
    aws_access_key_id=AWS_ACCESS_KEY,
    aws_secret_access_key=AWS_SECRET_KEY,
)


async def redis_consumer():
    # Redis 연결 생성 (redis.asyncio 사용)
    redis = aioredis.from_url(f"redis://{REDIS_HOST}:{REDIS_PORT}", encoding="utf-8", decode_responses=True)

    # Consumer Group 생성 (이미 존재하면 예외 처리)
    try:
        await redis.xgroup_create(STREAM_NAME, CONSUMER_GROUP_NAME, id="$", mkstream=True)
        print(f"Consumer group '{CONSUMER_GROUP_NAME}' created on stream '{STREAM_NAME}'.")
    except Exception as e:
        print(f"Consumer group '{CONSUMER_GROUP_NAME}' may already exist: {e}")

    # 무한 루프로 Redis 스트림에서 메시지를 읽어 처리
    while True:
        try:
            messages = await redis.xreadgroup(
                groupname=CONSUMER_GROUP_NAME,
                consumername=CONSUMER_NAME,
                streams={STREAM_NAME: '>'},
                count=1,
                block=1000  # 밀리초 단위의 타임아웃
            )
            if messages:
                for stream, msgs in messages:
                    for msg_id, msg in msgs:
                        print(f"[Consumer: {CONSUMER_NAME}] Received message {msg_id}: {msg}")
                        result = await process_message(msg)
                        print(result)
                        await send_result_to_spring(result)
                        await redis.xack(STREAM_NAME, CONSUMER_GROUP_NAME, msg_id)
        except Exception as e:
            print(f"[Consumer: {CONSUMER_NAME}] Error: {e}")
        await asyncio.sleep(0.1)


async def process_message(message: dict) -> dict:
    """
    메시지 처리 로직
    """
    try:
        correlationId = message["correlationId"].strip('"').strip("'")
        userId = message.get("userId", "unknown")
        challengeId = message.get("challengeId", "unknown")
        songUrl = message.get("songUrl", "unknown").strip('"')
        videoUrl = message.get("videoUrl", "unknown").strip('"')

        # URL 유효성 검사
        if not all([songUrl.startswith('http'), videoUrl.startswith('http')]):
            raise ValueError("잘못된 URL 형식입니다.")

        result = audioProcessing.calculateSimilarity(songUrl, videoUrl)

        pitch_similarities = [float(x) for x in result[1]]
        tempo_similarities = [float(x) for x in result[0]]
        final_result = float(result[2])

        # 결과 유효성 검사
        if not all(0 <= x <= 1 for x in pitch_similarities + tempo_similarities) or not 0 <= final_result <= 1:
            raise ValueError("유사도 계산 결과가 유효하지 않습니다.")

        res = {
            "correlationId": correlationId,
            "userId": userId,
            "challengeId": challengeId,
            "pitchSimilarities": pitch_similarities,
            "tempoSimilarities": tempo_similarities,
            "result": final_result,
            "videoUrl": videoUrl,
            "status": "success",  # 성공 상태 추가
        }
        return res

    except ValueError as e:
        print(f"유사도 분석 오류: {e}")
        return {
            "correlationId": correlationId,
            "userId": userId,
            "challengeId": challengeId,
            "error": str(e),
            "status": "error",
            "errorCode": "SIMILARITY_CALCULATION_ERROR"
        }
    except Exception as e:
        print(f"예상치 못한 오류: {e}")
        return {
            "correlationId": correlationId,
            "userId": userId,
            "challengeId": challengeId,
            "error": "내부 서버 오류가 발생했습니다.",
            "status": "error",
            "errorCode": "INTERNAL_SERVER_ERROR"
        }


async def send_result_to_spring(result: dict):
    """
    처리 결과를 스프링 서버의 결과 수신 엔드포인트로 전송합니다.
    """
    async with httpx.AsyncClient() as client:
        try:
            response = await client.post(SPRING_SERVER_RESULT_URL, json=result)
            if response.status_code == 201:
                print(f"Successfully sent result for userId {result['userId']}")
            else:
                print(f"Failed to send result for userId {result['userId']}: {response.status_code}")
        except Exception as e:
            print(f"Error sending result: {e}")


if __name__ == '__main__':
    asyncio.run(redis_consumer())
