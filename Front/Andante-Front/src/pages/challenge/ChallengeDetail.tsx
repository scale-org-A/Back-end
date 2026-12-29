import axios from "axios";
import { useEffect, useState } from "react";
import { useQuery } from "@tanstack/react-query";
import { useParams } from "react-router";
import {
	ChallengeHeader,
	ChallengeParticipation,
	ChallengeRecords,
	ChallengeRewards,
	ChallengeSheet,
	ChallengeSimilarity,
	ChallengeSong,
	ChallengeHeaderSkeleton,
	ChallengeRewardSkeleton,
	ChallengeParticipationSkeleton,
	ChallengeSongSkeleton,
	ChallengeSheetSkeleton,
	ChallengeRecordsSkeleton,
	ChallengeSimilaritySkeleton,
} from "@/components/Challenge";
import { getChallengeAPI } from "@/api/challenge";
import { ChallengeDetailAPIResponse } from "@/types/Challenge";
import baseS3Url from "@/api/s3Uri-commons.ts";

async function checkFileExists(url: string): Promise<boolean> {
	try {
		await axios.head(url);
		return true;
	} catch (error) {
		return false;
	}
}

export default function ChallengeDetail() {
	const { challengeId } = useParams<{ challengeId: string }>();

	const { data: challengeDetailData, isLoading: isChallengeDetailLoading } =
		useQuery<ChallengeDetailAPIResponse>({
			queryKey: ["getChallengeAPI", challengeId],
			queryFn: () => getChallengeAPI(challengeId!),
			staleTime: 1000 * 60 * 5,
			enabled: !!challengeId,
		});

	const songId = challengeDetailData?.song.songId;
	const wavUrl = `${baseS3Url}/system/song/${songId}.wav`;
	const mp3Url = `${baseS3Url}/system/song/${songId}.mp3`;
	const [audioUrl, setAudioUrl] = useState<string | null>(null);

	useEffect(() => {
		async function fetchAudioUrl() {
			if (songId) {
				// .wav 파일이 존재하는지 확인
				const fileExists = await checkFileExists(wavUrl);
				if (fileExists) {
					setAudioUrl(wavUrl); // .wav 파일이 있으면 사용
				} else {
					setAudioUrl(mp3Url); // .wav 파일이 없으면 .mp3 파일 사용
				}
			}
		}

		fetchAudioUrl();
	}, [songId, wavUrl, mp3Url]);

	if (!challengeDetailData || isChallengeDetailLoading) {
		return (
			<div className="flex flex-col gap-6 w-full max-w-[560px] mx-auto">
				<ChallengeHeaderSkeleton />
				<ChallengeRewardSkeleton />
				<ChallengeParticipationSkeleton />
				<ChallengeSongSkeleton />
				<ChallengeSheetSkeleton />
				<ChallengeRecordsSkeleton />
				<ChallengeSimilaritySkeleton />
			</div>
		);
	}

	return (
		<div className="flex flex-col gap-6 w-full max-w-[600px] mx-auto">
			{/* 상단 헤더 섹션 */}
			{challengeId && (
				<ChallengeHeader
					challengeId={challengeDetailData.challengeId}
					challengeTitle={challengeDetailData.challengeTitle}
					composerName={challengeDetailData.song.composerName}
					level={challengeDetailData.song.level}
					moods={challengeDetailData.song.moods}
					likes={challengeDetailData.likes}
					isLiked={challengeDetailData.isLiked}
					runtime={challengeDetailData.song.runtime}
					challengeImgUrl={challengeDetailData.challengeImgUrl}
				/>
			)}

			<div className="flex flex-col px-5 gap-6">
				{/* 뱃지와 경험치 섹션 */}
				<ChallengeRewards
					challengeId={challengeDetailData.challengeId}
					exp={500}
				/>

				{/* 참여자 수와 버튼 섹션 */}
				<ChallengeParticipation
					participantCount={challengeDetailData.challengers}
					challengeDetailData={challengeDetailData}
				/>

				{/* 음원 섹션 */}
				{audioUrl && <ChallengeSong audioUrl={audioUrl} />}

				{/* 악보 섹션 */}
				{challengeDetailData.song.sheetUrl && (
					<ChallengeSheet
						songTitle={challengeDetailData.song.songTitle}
						sheetUrl={`
						${baseS3Url}/system/sheet/${challengeDetailData.song.songId}.pdf
					`}
					/>
				)}

				{/* 최근 도전 기록 그래프 */}
				<ChallengeRecords challengeId={challengeDetailData.challengeId} />

				{/* 유사도 랭킹 섹션 */}
				{challengeId && <ChallengeSimilarity challengeId={challengeId} />}
			</div>
		</div>
	);
}
