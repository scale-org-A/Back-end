import librosa
import numpy as np
from scipy.spatial.distance import cosine, euclidean
import matplotlib.pyplot as plt
import soundfile as sf
import time
from joblib import Parallel, delayed
from joblib import cpu_count
import scipy.signal as signal
from librosa.sequence import dtw
import os
import soundfile as sf
from librosa.core import piptrack
from librosa.onset import onset_detect
from scipy.signal import wiener
import requests
import tempfile


def detect_activity(y, sr):

    # 시작과 끝의 시간 계산
    start_time = 0  # trim을 사용하면 시작 시점은 항상 0
    end_time = librosa.get_duration(y = y, sr=sr)

    return start_time, end_time

def load_audio_files(ref_path, user_path,save_path = None, target_sr=22050, top_db=30):
    # URL에서 임시 파일로 다운로드

    def download_from_url(url):
        url = url.strip('"')
        response = requests.get(url)
        if response.status_code != 200:
            raise Exception(f"Failed to download file from {url}")
            
        # 임시 파일 생성
        temp = tempfile.NamedTemporaryFile(delete=False, suffix='.wav')
        temp.write(response.content)
        temp.close()
        return temp.name
    
    try:   
        # URL에서 파일 다운로드
        ref_temp_path = download_from_url(ref_path)
        user_temp_path = download_from_url(user_path)
         
        # librosa로 음원 로드
        y_ref, sr_ref = librosa.load(ref_temp_path, sr=target_sr)
        y_user, sr_user = librosa.load(user_temp_path, sr=target_sr)

        # 기본 검증
        if len(y_ref) == 0 or len(y_user) == 0:
            raise ValueError("음원 데이터가 비어있습니다.")

        # 무음에 가까운지 검사 (RMS 에너지로 확인)
        rms_ref = librosa.feature.rms(y=y_ref)
        rms_user = librosa.feature.rms(y=y_user)

        if np.mean(rms_ref) < 0.01:  # 임계값은 조정 가능
            raise ValueError("기준 음원이 무음에 가깝습니다.")
        if np.mean(rms_user) < 0.01:
            raise ValueError("사용자 음원이 무음에 가깝습니다.")

        # 길이 차이 검증 (2분 이상 차이나면 예외)
        duration_ref = librosa.get_duration(y=y_ref, sr=sr_ref)
        duration_user = librosa.get_duration(y=y_user, sr=sr_user)
        if abs(duration_ref - duration_user) > 120:
            raise ValueError("곡 길이의 차이는 2분 이하여야 합니다.")

        # 1. 무음 제거 (Trim 적용)
        y_ref, _ = librosa.effects.trim(y_ref, top_db=top_db)
        y_user, _ = librosa.effects.trim(y_user, top_db=top_db)

        y_ref = librosa.resample(y_ref, orig_sr=sr_ref, target_sr=22050)
        y_user = librosa.resample(y_user, orig_sr=sr_user, target_sr=22050)

        # 20개 구간으로 나누기
        num_segments = 20
        segment_length_ref = len(y_user) // num_segments

        # # 유저원본 음원 저장
        # for i in range(num_segments):
        #   start = i * segment_length_ref
        #   end = start + segment_length_ref if i < num_segments - 1 else len(y_user)  # 마지막 구간 예외 처리
        #   segment = y_user[start:end]

        # 🔹 soundfile을 사용하여 저장
        # ref_segment_path = os.path.join(save_path, f"ref_segment.wav")
        # sf.write(ref_segment_path, segment, sr_ref)

        # 정규화 (Normalize) (진폭)
        y_ref = librosa.util.normalize(y_ref)
        y_user = librosa.util.normalize(y_user)

        # 노이즈 제거
        y_ref = wiener(y_ref)
        y_user = wiener(y_user)

        return y_ref, sr_ref, y_user, sr_user
    
    finally:
        # 임시 파일 삭제
        if 'ref_temp_path' in locals():
            os.unlink(ref_temp_path)
        if 'user_temp_path' in locals():
            os.unlink(user_temp_path)


def calculate_tempo_similarities(y_ref, y_user_active, sr_ref, sr_user, num_segments=20, hop_length=512):
    """
    구간별 템포 유사도를 calculate_tempo_similarities는 onset_detect를 활용하여
    음이 눌린 시간(오프셋)을 기준으로 템포를 추정하고 유사도를 계산합니다.
    """
    # 활동 구간과 기준 음원을 num_segments 개의 구간으로 나누기
    segment_length_ref = len(y_ref) // num_segments
    segment_length_user = len(y_user_active) // num_segments

    ref_segments = [
        y_ref[i * segment_length_ref:(i + 1) * segment_length_ref]
        for i in range(num_segments)
    ]
    user_segments = [
        y_user_active[i * segment_length_user:(i + 1) * segment_length_user]
        for i in range(num_segments)
    ]

    tempo_similarities = []
    for i in range(num_segments):
        # 세그먼트가 비어있으면 0.0 처리
        if len(ref_segments[i]) == 0 or len(user_segments[i]) == 0:
            tempo_similarities.append(0.0)
            continue

        # onset_detect을 사용하여 음의 시작 지점 감지
        onset_frames_ref = librosa.onset.onset_detect(y=ref_segments[i], sr=sr_ref, hop_length=hop_length,
                                                      units='frames', backtrack=True)
        onset_frames_user = librosa.onset.onset_detect(y=user_segments[i], sr=sr_user, hop_length=hop_length,
                                                       units='frames', backtrack=True)

        # 두 구간에서 음이 눌린 시간(프레임 간 차이) 계산
        if len(onset_frames_ref) < 2 or len(onset_frames_user) < 2:
            tempo_similarities.append(0.0)
            continue

        # 템포 추정: 연속된 시작 지점들의 차이를 이용해 템포를 추정

        tempo_ref_estimated = np.mean(np.diff(onset_frames_ref)) / sr_ref * 60
        tempo_user_estimated = np.mean(np.diff(onset_frames_user)) / sr_user * 60

        # 템포 유사도 계산
        if tempo_ref_estimated == 0:
            tempo_sim = 1e-10
        else:
            tempo_sim = 1.0 - abs(tempo_ref_estimated - tempo_user_estimated) / (
                max(tempo_ref_estimated, tempo_user_estimated, 1e-10))

        # 음수 유사도를 방지하기 위해 0보다 작은 값은 0으로 설정
        tempo_sim = max(1e-5, tempo_sim)

        tempo_similarities.append(float(tempo_sim))

    return tempo_similarities


def align_audio_by_dtw_with_cens(ref_slice, user_slice, sr_ref, sr_user, hop_length=512):
    """
    음향의 차이를 줄이기 위한 스케일링을 적용한 DTW
    """
    cens_ref = librosa.feature.chroma_cens(y=ref_slice, sr=sr_ref, hop_length=hop_length, norm=2)
    cens_user = librosa.feature.chroma_cens(y=user_slice, sr=sr_user, hop_length=hop_length, norm=2)

    # DTW 제약 조건 설정
    step_sizes = np.array([[1, 1], [1, 2], [2, 1]])
    weights_add = np.array([1.0, 1.2, 1.2])
    weights_mul = np.array([1.0, 1.2, 1.2])

    # DTW 계산 (제약 조건 추가)
    try:
        D, wp = dtw(cens_ref + 1e-10, cens_user + 1e-10,
                    metric='cosine',
                    global_constraints=True,
                    band_rad=0.25,  # Sakoe-Chiba 밴드 반경
                    step_sizes_sigma=step_sizes,
                    weights_add=weights_add,
                    weights_mul=weights_mul)
    except:
        return None, None;

    wp = np.array(wp)
    # 전체 길이 중 최대값을 기준으로 매칭 비율 계산
    total_length = max(cens_ref.shape[0], cens_user.shape[0])
    matching_ratio = len(wp) / total_length

    # 매칭된 길이가 너무 짧은 경우 페널티 부여
    if len(wp) < max(cens_ref.shape[1], cens_user.shape[1]) * 0.5:
        return None, None  # 또는 매우 낮은 유사도를 반환하도록 처리

    aligned_ref = cens_ref[:, wp[:, 0]]
    aligned_user = cens_user[:, wp[:, 1]]

    return aligned_ref, aligned_user


def calculate_cens_similarity_dtw(ref_segment, user_segment, sr_ref, sr_user, hop_length=512):
    """
    DTW로 정렬 후 CENS 기반 음향 유사도 계산
    """
    aligned_ref, aligned_user = align_audio_by_dtw_with_cens(ref_segment, user_segment, sr_ref, sr_user, hop_length)

    # 정렬 실패 시 낮은 유사도 반환
    if aligned_ref is None or aligned_user is None:
        return 0.1

    # 길이 맞추기
    target_length = aligned_ref.shape[1]
    # aligned_ref = librosa.util.fix_length(aligned_ref, size=target_length, axis=1)
    aligned_user = librosa.util.fix_length(aligned_user, size=target_length, axis=1)

    # 코사인 거리 계산
    dist = cosine(aligned_ref.flatten() + 1e-10, aligned_user.flatten() + 1e-10)
    similarity = 1.0 - dist

    return similarity


def extract_pitch_using_piptrack(audio_signal, sr, hop_length=512):
    """
    주어진 오디오 신호에서 piptrack을 사용해 피치를 추출하는 함수.
    :param audio_signal: 오디오 신호
    :param sr: 샘플링 레이트
    :param hop_length: 슬라이딩 윈도우 간격
    :return: 피치 배열
    """
    # 피치 추출 (Piptrack)
    pitch, _ = piptrack(y=audio_signal, sr=sr, hop_length=hop_length)

    # 피치 배열에서 각 타임스텝에서의 최대 주파수 추출
    pitch_max = np.max(pitch, axis=0)
    return pitch_max


def align_audio_by_dtw(ref_pitch, user_pitch):
    """
    두 피치 신호 간의 유사성을 맞추기 위해 DTW를 사용하여 정렬.
    :param ref_pitch: 기준 음원의 피치 배열
    :param user_pitch: 사용자 음원의 피치 배열
    :return: 정렬된 피치 신호
    """
    # DTW 제약 조건 설정
    step_sizes = np.array([[1, 1], [1, 2], [2, 1]])
    weights_add = np.array([1.0, 1.2, 1.2])
    weights_mul = np.array([1.0, 1.2, 1.2])

    try:
        # DTW 계산 (비용 행렬을 사용)
        D, wp = dtw(ref_pitch + 1e-10, user_pitch + 1e-10,
                    metric='cosine',
                    global_constraints=True,
                    band_rad=0.25,  # Sakoe-Chiba 밴드 반경
                    step_sizes_sigma=step_sizes,
                    weights_add=weights_add,
                    weights_mul=weights_mul)

    except:
        return None, None

    wp = np.array(wp)

    # 매칭된 길이가 너무 짧은 경우
    if len(wp) < max(ref_pitch.shape[0], user_pitch.shape[0]) * 0.5:
        return None, None

    aligned_ref = ref_pitch[wp[:, 0]]
    aligned_user = user_pitch[wp[:, 1]]

    return aligned_ref, aligned_user


def calculate_pip_similarity(ref_audio, user_audio, sr_ref, sr_user, hop_length=512):
    """
    두 음원의 피치 유사도를 계산하는 함수
    :param ref_audio: 기준 음원의 오디오 신호
    :param user_audio: 사용자 음원의 오디오 신호
    :param sr_ref: 기준 음원의 샘플링 레이트
    :param sr_user: 사용자 음원의 샘플링 레이트
    :param hop_length: 슬라이딩 윈도우 간격
    :return: 코사인 유사도 (0 ~ 1, 1이 가장 유사)
    """
    # 피치 추출
    ref_pitch = extract_pitch_using_piptrack(ref_audio, sr_ref, hop_length)
    user_pitch = extract_pitch_using_piptrack(user_audio, sr_user, hop_length)

    # 두 피치 신호를 DTW로 정렬
    aligned_ref, aligned_user = align_audio_by_dtw(ref_pitch, user_pitch)

    # 정렬 실패 시 낮은 유사도 반환
    if aligned_ref is None or aligned_user is None:
        return 0.1

    # 코사인 유사도 계산
    similarity = 1 - cosine(aligned_ref, aligned_user)

    # similarity *= match_ratio
    return similarity


# def save_audio_segments(y, sr, segment_length, hop_length, output_dir, segment_idx):
#     """
#     슬라이딩 윈도우로 구간을 자르고, 각 구간을 파일로 저장합니다.

#     :param y: 음원 데이터
#     :param sr: 샘플링 레이트
#     :param segment_length: 구간의 길이 (샘플)
#     :param hop_length: 슬라이딩 윈도우의 이동 간격 (샘플)
#     :param output_dir: 저장할 디렉토리
#     :param segment_idx: 구간 인덱스 (파일명에 사용)
#     """
#     # 구간 저장
#     output_filename = f"{output_dir}/segment_{segment_idx+1}.wav"
#     sf.write(output_filename, y, sr)
#     print(f"Segment {segment_idx+1} saved to {output_filename}")

def sliding_window_with_reference(ref_slice, user_slice, sr_ref, sr_user, num_segments=20, hop_length=512,
                                  reference_ratio=0.2):
    """
    슬라이딩 윈도우를 사용하여 음원 구간을 처리하고, 유사도를 계산합니다. 각 구간을 10% 오버랩하여 저장합니다.
    :param ref_slice: 기준 음원
    :param user_slice: 사용자 음원
    :param sr_ref: 기준 음원 샘플링 레이트
    :param sr_user: 사용자 음원 샘플링 레이트
    :param num_segments: 분석할 구간의 수
    :param hop_length: 슬라이딩 윈도우의 간격
    :param reference_ratio: 이전 구간에서 몇 퍼센트를 참고할지
    :param output_dir: 저장할 디렉토리
    :return: 각 구간에 대한 유사도 리스트
    """
    # 세그먼트 길이 계산 (공백 제거 후)
    segment_length_ref = len(ref_slice) // num_segments
    segment_length_user = len(user_slice) // num_segments

    similarities = []
    for i in range(num_segments):
        # 오버랩을 고려한 시작과 끝 인덱스 계산
        start_ref = int(i * segment_length_ref * (1 - reference_ratio))  # 오버랩 고려
        end_ref = start_ref + segment_length_ref

        start_user = int(i * segment_length_user * (1 - reference_ratio))  # 오버랩 고려
        end_user = start_user + segment_length_user

        # 마지막 구간 처리
        if i == num_segments - 1:  # 마지막 구간일 때
            end_ref = len(ref_slice)
            end_user = len(user_slice)

        ref_segment = ref_slice[start_ref:end_ref]
        user_segment = user_slice[start_user:end_user]

        # CENS 유사도 계산
        cens_sim = calculate_cens_similarity_dtw(ref_segment, user_segment, sr_ref, sr_user, hop_length)
        pip_sim = calculate_pip_similarity(ref_segment, user_segment, sr_ref, sr_user)
        combined_similarity = cens_sim * 0.7 + pip_sim * 0.3
        similarities.append(combined_similarity)

    return similarities

def calculateSimilarity(ref_path, user_path, save_path = None):
    try:
        # 1. 음원 로드
        start_time_total = time.time()
        y_ref, sr_ref, y_user, sr_user = load_audio_files(ref_path, user_path, save_path)
        end_time_total = time.time()
        print(f"음원 로드 시간: {end_time_total - start_time_total:.2f} 초")

        # 2. 활동 구간 감지
        start_time_activity = time.time()
        start_time_sec, end_time_sec = detect_activity(y_user, sr_user)
        end_time_activity = time.time()
        print(f"활동 구간 감지 시간: {end_time_activity - start_time_activity:.2f} 초")
        print(f"연주 시작 시점: {start_time_sec:.2f} 초")
        print(f"연주 종료 시점: {end_time_sec:.2f} 초")

        start_time_sec2, end_time_sec2 = detect_activity(y_ref, sr_ref)

        # 3. 활동 구간만 추출
        y_user_active = y_user[int(start_time_sec * sr_user):int(end_time_sec * sr_user)]
        print(f"활동 구간 길이: {len(y_user_active)/sr_user:.2f} 초")

        y_ref = y_ref[int(start_time_sec2 * sr_ref):int(end_time_sec2 * sr_ref)]

        # 4. 템포 유사도 계산
        start_time_tempo = time.time()
        tempo_similarities = calculate_tempo_similarities(
          y_ref, y_user_active, sr_ref, sr_user, num_segments=20
        )

        if np.mean(tempo_similarities) > 95.0:
          return [0.0], [0.0], 0.0

        end_time_tempo = time.time()
        print(f"템포 유사도 계산 시간: {end_time_tempo - start_time_tempo:.2f} 초")
        print("템포 유사도:", tempo_similarities)
        print(np.mean(tempo_similarities))


        # 5. 피치 유사도 계산
        start_time_pitch = time.time()

        pitch_similarities = sliding_window_with_reference(
            y_ref, y_user_active, sr_ref, sr_user, num_segments=20
        )

        end_time_pitch = time.time()
        print(f"피치 유사도 계산 시간: {end_time_pitch - start_time_pitch:.2f} 초")
        print("피치 유사도:", pitch_similarities)
        print(np.mean(pitch_similarities))

        if np.mean(pitch_similarities) > 95.0:
          return [0.0], [0.0], 0.0

        # 7. 종합 유사도 계산
        start_time_overall = time.time()
        overall_similarities = []
        for i in range(len(tempo_similarities)):
            tempo_sim = tempo_similarities[i]
            pitch_sim = pitch_similarities[i]

            # NaN 또는 Inf 값 처리
            if np.isnan(tempo_sim) or np.isinf(tempo_sim):
                tempo_sim = 0.0
            if np.isnan(pitch_sim) or np.isinf(pitch_sim):
                pitch_sim = 0.0

            overall_similarity = 0.5 * tempo_sim + 0.5 * pitch_sim
            overall_similarities.append(overall_similarity)
        end_time_overall = time.time()
        print(f"종합 유사도 계산 시간: {end_time_overall - start_time_overall:.2f} 초")

        # 종합 유사도 전체 평균 계산 및 출력
        overall_average = np.mean(overall_similarities) if len(overall_similarities) > 0 else 0.0
        print(f"종합 유사도 평균: {overall_average:.2f}")

        # 템포 유사도, 피치 유사도, 전체 평균을 리스트 형태로 반환
        return [
            [float(x) for x in tempo_similarities],  # 템포 유사도 리스트
            [float(x) for x in pitch_similarities],  # 피치 유사도 리스트
            float(overall_average)                   # 전체 평균
        ]

    except requests.exceptions.RequestException as e:
        print(f"음원 다운로드 실패: {e}")
        raise ValueError("음원 파일을 다운로드할 수 없습니다.")
    except ValueError as e:
        print(f"유사도 분석 오류: {e}")
        raise
    except Exception as e:
        print(f"예상치 못한 오류 발생: {str(e)}")
        raise ValueError("유사도 분석 중 오류가 발생했습니다.")
