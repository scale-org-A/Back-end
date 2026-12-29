import React, { useState, useRef, useEffect } from "react";
import { ChallengeSimilarityResultProps } from "@/types/Challenge.ts";
import { Card } from "@/components/ui/card.tsx";
import ChallengeUploadTitle from "./ChallengeUploadTitle";

export default function ChallengeSimilarityResult({
    nickname,
    pitchSimilarities,
    tempoSimilarities,
    similarity,
    videoUrl
}: ChallengeSimilarityResultProps) {
    const [startTime, setStartTime] = useState<string>("00:00");
    const [endTime, setEndTime] = useState<string>("00:00");
    const videoRef = useRef<HTMLVideoElement>(null);
    const [isPlaying, setIsPlaying] = useState(false);
    const [videoDuration, setVideoDuration] = useState<number>(0);
    const [selectedPoints, setSelectedPoints] = useState<number[]>([]);
    const [isSelecting, setIsSelecting] = useState<boolean>(false);

    // eslint-disable-next-line consistent-return
    useEffect(() => {
        const video = videoRef.current;
        if (video) {
            const handleLoadedMetadata = () => {
                setVideoDuration(video.duration);
            };
            video.addEventListener('loadedmetadata', handleLoadedMetadata);

            return () => {
                video.removeEventListener('loadedmetadata', handleLoadedMetadata);
            };
        }
    }, []);

    const pitchAverage = pitchSimilarities.length > 0
        ? (pitchSimilarities.reduce((sum, value) => sum + value, 0) / pitchSimilarities.length * 100).toFixed(1)
        : "0";

    const tempoAverage = tempoSimilarities.length > 0
        ? (tempoSimilarities.reduce((sum, value) => sum + value, 0) / tempoSimilarities.length * 100).toFixed(1)
        : "0";

    const getSegmentColor = (pitch: number, tempo: number) => {
        const avgValue = (pitch + tempo) / 2;
        const hue = avgValue * 240;
        const saturation = 85 + (avgValue * 15);
        const lightness = 35 + (avgValue * 20);
        return `hsl(${hue}, ${saturation}%, ${lightness}%)`;
    };

    const formatTime = (seconds: number): string => {
        const minutes = Math.floor(seconds / 60);
        const remainingSeconds = Math.floor(seconds % 60);
        return `${minutes.toString().padStart(2, '0')}:${remainingSeconds.toString().padStart(2, '0')}`;
    };

    const timeToSeconds = (timeStr: string): number => {
        const [minutes, seconds] = timeStr.split(":").map(Number);
        return minutes * 60 + seconds;
    };

    const handlePlaySegment = (startSeconds?: number, endSeconds?: number) => {
        const video = videoRef.current;
        if (!video) return;

        if (isPlaying) {
            video.pause();
            setIsPlaying(false);
            return;
        }

        const start = startSeconds ?? timeToSeconds(startTime);
        const end = endSeconds ?? timeToSeconds(endTime);

        video.currentTime = start;
        video.play().catch((error) => {
            throw new Error(`Video play failed: ${error}`);
        });

        setIsPlaying(true);

        const checkTime = () => {
            if (video.currentTime >= end) {
                video.pause();
                setIsPlaying(false);
                video.removeEventListener('timeupdate', checkTime);
            }
        };

        video.addEventListener('timeupdate', checkTime);
    };

    const handleSegmentClick = (event: React.MouseEvent<HTMLDivElement> | React.KeyboardEvent<HTMLDivElement>) => {
        if ('key' in event) {
            // KeyboardEvent일 경우 Enter 또는 Space 키가 눌렸는지 확인
            if (event.key !== "Enter" && event.key !== " ") {
                return;
            }
        } else {
            // MouseEvent일 경우 click 좌표 계산
            const rect = event.currentTarget.getBoundingClientRect();
            const clickPosition = event.clientX - rect.left;
            const percentage = (clickPosition / rect.width) * 100;
            const timeInSeconds = (percentage / 100) * videoDuration;

            if (!isSelecting) {
                setSelectedPoints([timeInSeconds]);
                setIsSelecting(true);
                setStartTime(formatTime(timeInSeconds));
            } else {
                const newPoints = [...selectedPoints, timeInSeconds].sort((a, b) => a - b);
                setSelectedPoints(newPoints);
                setIsSelecting(false);

                setStartTime(formatTime(newPoints[0]));
                setEndTime(formatTime(newPoints[1]));
                handlePlaySegment(newPoints[0], newPoints[1]);
            }
        }
    };


    const handleReset = () => {
        setSelectedPoints([]);
        setIsSelecting(false);
        setStartTime("00:00");
        setEndTime("00:00");
        setIsPlaying(false);
        
        const video = videoRef.current;
        if (video) {
            video.pause();
            video.currentTime = 0;
        }
    };

    // 세그먼트 생성
    const createSegments = () => {
        const segments = [];
        
        // 연속적인 그라데이션 바 생성
        segments.push(
            <div
                key="gradient-bar"
                className="absolute h-full w-full cursor-pointer"
                onClick={handleSegmentClick}
                role="button"
                tabIndex={0}
                onKeyDown={handleSegmentClick}
                aria-label="bar"
                style={{
                    background: `linear-gradient(90deg, ${  
                        pitchSimilarities.map((pitch, i) => {
                            const tempo = tempoSimilarities[i];
                            return `${getSegmentColor(pitch, tempo)} ${(i/pitchSimilarities.length)*100}%`
                        }).join(', ')  })`,
                    opacity: 0.8,
                    filter: 'blur(4px)',
                }}
            />
        );

        // 선택된 포인트 표시
        selectedPoints.forEach((point) => {
            const position = (point / videoDuration) * 100;
            segments.push(
                <div
                    key={`marker-${point}`}
                    className="absolute top-1/2 transform -translate-y-1/2 flex flex-col items-center pointer-events-none"
                    style={{
                        left: `${position}%`,
                        transform: 'translate(-50%, -50%)',
                        zIndex: 50
                    }}
                >
                    <div className="w-4 h-4 rounded-full bg-white border-2 border-[#14B8CF] shadow-lg" />
                </div>
            );
        });

        // 선택 구간 표시
        if (selectedPoints.length === 2) {
            segments.push(
                <div
                    key="selection-range"
                    className="absolute top-1/2 transform -translate-y-1/2 pointer-events-none"
                    style={{
                        left: `${(selectedPoints[0] / videoDuration) * 100}%`,
                        width: `${((selectedPoints[1] - selectedPoints[0]) / videoDuration) * 100}%`,
                        height: '2px',
                        background: '#14B8CF',
                        zIndex: 45,
                        boxShadow: '0 0 4px rgba(20, 184, 207, 0.5)'
                    }}
                />
            );
        }

        return segments;
    };

    return (
        <div className="flex flex-col w-full rounded-2xl gap-3">
            <ChallengeUploadTitle boldText={`${nickname}`} text="님의 유사도는..." />
            <Card className="flex flex-col gap-6 bg-[#F7F7FA] p-5 text-[18px] font-semibold dark:bg-gray-700 dark:text-gray-200">
                {/* 음정 유사도 */}
                <div className="flex justify-between items-center text-gray-500 dark:text-gray-200">
                    <span>음정 유사도</span>
                    <span>{pitchAverage}%</span>
                </div>

                {/* 템포 유사도 */}
                <div className="flex justify-between items-center text-gray-500 dark:text-gray-200">
                    <span>템포 유사도</span>
                    <span>{tempoAverage}%</span>
                </div>

                {/* 종합 유사도 */}
                <div className="flex justify-between items-center text-[#00C2B3]">
                    <span>종합 유사도</span>
                    <span>{similarity}%</span>
                </div>

                {/* 유사도 바 */}
                <div className="w-full h-10 bg-gray-50 dark:bg-gray-800 rounded-full overflow-hidden relative">
                    <div className="relative w-full h-full">
                        {createSegments()}
                    </div>
                    {/* 선택 영역 설명 텍스트 */}
                    {selectedPoints.length === 2 && (
                        <div className="absolute -bottom-16 left-0 right-0 flex justify-center">
                            <div className="flex items-center gap-2 text-sm text-gray-600 dark:text-gray-300">
                                <div className="w-2 h-2 bg-[#14B8CF] dark:bg-[#0288a6] rounded-full" />
                                <span>{startTime} ~ {endTime} 구간이 선택되었습니다</span>
                            </div>
                        </div>
                    )}
                </div>
                {/* 색상 범례 */}
                <div className="flex justify-center gap-4 text-sm text-[#9B9B9B] dark:text-gray-300">
                    <div className="flex items-center gap-2">
                        <div className="w-20 h-3 rounded-full"
                             style={{
                                 background: 'linear-gradient(90deg, hsl(0, 90%, 45%) 0%, hsl(60, 90%, 45%) 25%, hsl(120, 90%, 45%) 50%, hsl(180, 90%, 45%) 75%, hsl(240, 90%, 45%) 100%)',
                                 boxShadow: '0 0 8px rgba(0, 0, 0, 0.2)'
                             }} />
                        <span>유사도</span>
                    </div>
                </div>

                {/* 설명 텍스트 */}
                <p className="text-sm text-[#9B9B9B] text-center dark:text-gray-400">
                    구간을 클릭하면 해당 구간의 음원을 재생할 수 있어요
                </p>
                {/* 구간 재생 컨트롤 */}
                <div className="flex flex-col gap-4 mt-4">
                    <div className="flex justify-between items-center">
                        <div className="flex items-center gap-12">
                            <div className="space-x-2">
                                <span className="text-sm text-gray-500">시작</span>
                                <input
                                    type="text"
                                    value={startTime}
                                    onChange={(e) => setStartTime(e.target.value)}
                                    placeholder="00:00"
                                    className="w-16 px-2 py-1 text-sm border rounded text-center dark:bg-gray-600 dark:border-gray-500 dark:text-gray-200"
                                    pattern="[0-9]{2}:[0-9]{2}"
                                />
                            </div>
                            <div className="space-x-2">
                                <span className="text-sm text-gray-500">끝</span>
                                <input
                                    type="text"
                                    value={endTime}
                                    onChange={(e) => setEndTime(e.target.value)}
                                    placeholder="00:00"
                                    className="w-16 px-2 py-1 text-sm border rounded text-center dark:bg-gray-600 dark:border-gray-500 dark:text-gray-200"
                                    pattern="[0-9]{2}:[0-9]{2}"
                                />
                            </div>
                        </div>
                        <div className="flex gap-2">
                            <button
                                type="button"
                                onClick={() => handlePlaySegment()}
                                className="px-4 py-1 bg-[#00C2B3] text-white rounded-full text-sm hover:bg-[#00A299] dark:bg-[#0288a6] dark:hover:bg-[#026d8a]"
                            >
                                {isPlaying ? "정지" : "구간 재생"}
                            </button>
                            <button
                                type="button"
                                onClick={handleReset}
                                className="px-4 py-1 bg-gray-200 text-gray-700 rounded-full text-sm hover:bg-gray-300 dark:bg-gray-600 dark:text-gray-200 dark:hover:bg-gray-500"
                            >
                                초기화
                            </button>
                        </div>
                    </div>
                    {/* eslint-disable-next-line jsx-a11y/media-has-caption */}
                    <video
                        ref={videoRef}
                        src={videoUrl}
                        className="w-full rounded-lg dark:bg-gray-800"
                        controls={!isPlaying}
                    />
                </div>
            </Card>
        </div>
    );
}

