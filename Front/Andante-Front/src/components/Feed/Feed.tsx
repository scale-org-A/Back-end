import { useParams, useNavigate } from "react-router-dom";
import { useEffect } from "react";
import { useQuery } from "@tanstack/react-query";
import { FeedCardProps } from "@/types/Feed";
import { getFeedDetailAPI } from "@/api/feed";
import FeedDetailCard from "./FeedDetailCard";
import FeedDetailCompareWithMe from "./FeedDetailCompareWithMe";
import FeedDetailSongInfo from "./FeedDetailSongInfo";
import FeedDetailCardSkeleton from "./FeedDetailCardSkeleton";
import useUserStore from "@/lib/store/userStore.ts";
import {ChallengeRecords} from "@/components/Challenge";

export default function Feed() {
	const { feedId } = useParams<{ feedId: string }>();
	const { user } = useUserStore();
	const navigate = useNavigate();

	useEffect(() => {
		if (!feedId) {
			navigate("/error");
		}
	}, [feedId, navigate]);

	const { data: feedDetailData, isLoading: isFeedDetailLoading } =
		useQuery<FeedCardProps>({
			queryKey: ["getFeedDetailAPI", feedId],
			queryFn: () => getFeedDetailAPI(feedId!),
			staleTime: 3000 * 60 * 5,
			enabled: !!feedId,
		});

	useEffect(() => {
		if (!isFeedDetailLoading && !feedDetailData) {
			navigate("/error");
		}
	}, [isFeedDetailLoading, feedDetailData, navigate]);

	return (
		<div className="flex flex-col gap-10">
			{isFeedDetailLoading ? (
				<FeedDetailCardSkeleton />
			) : (
				feedDetailData && (
					<>
						{/* 피드 내용 */}
						<FeedDetailCard feedDetail={feedDetailData} />

						{/* 나와 비교하기 */}
						{feedDetailData.postUserId === user?.id ? (
							feedDetailData.song && (
								<div className="flex justify-center">
									<ChallengeRecords
										challengeId={feedDetailData.song.songId}
									/>
								</div>
							)
						) : (
							feedDetailData.myNickname &&
							feedDetailData.myProfileImage &&
							feedDetailData.song && (
								<FeedDetailCompareWithMe feedDetail={feedDetailData} />
							)
						)}
						{/* 곡 정보 */}
						{feedDetailData.song && (
							<FeedDetailSongInfo song={feedDetailData.song} />
						)}
					</>
				)
			)}
		</div>
	);
}
