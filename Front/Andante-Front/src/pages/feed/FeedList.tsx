import { useInfiniteQuery } from "@tanstack/react-query";
import { useRef, useCallback, useState } from "react";
import { ChallengeFeedCard } from "@/components/Feed";
import FeedCardSkeleton from "@/components/Feed/FeedCardSkeleton";
import { FeedListCardProps } from "@/types/Feed";
import { getFeedListPageAPI } from "@/api/feed";
import ScrollButton from "@/components/Feed/ScrollButton";
import useAuthStore from "@/lib/store/authStore";
import useUserStore from "@/lib/store/userStore";
import LoginDialog from "@/components/commons/LoginDialog";

export default function FeedList() {
	const { token } = useAuthStore();
	const { user } = useUserStore();
	const [showLoginDialog, setShowLoginDialog] = useState(false);

	const { data, fetchNextPage, hasNextPage, isFetchingNextPage, isLoading } =
		useInfiniteQuery({
			queryKey: ["getFeedList"],
			queryFn: ({ pageParam = 0 }) => getFeedListPageAPI(pageParam),
			initialPageParam: 0,
			getNextPageParam: (lastPage) => {
				if (!token) return 0;

				// recommendedPosts와 followPosts 둘 다 빈 배열이면 더 이상 데이터 없음.
				if (
					lastPage.recommendedPosts.length === 0 &&
					lastPage.followPosts.length === 0
				)
					return undefined;
				return lastPage.followCursor;
			},
		});
	const allRecommendPosts = data
		? data.pages.map((page) => page.recommendedPosts).flat()
		: [];
	const allFollowPosts = data
		? data.pages.map((page) => page.followPosts).flat()
		: [];

	const observerRef = useRef<IntersectionObserver | null>(null);
	const loadMoreRef = useCallback(
		(node: HTMLElement | null) => {
			if (isFetchingNextPage) return;
			if (observerRef.current) observerRef.current.disconnect();

			observerRef.current = new IntersectionObserver((entries) => {
				if (entries[0].isIntersecting && hasNextPage) {
					if (!token) {
						setShowLoginDialog(true);
						return;
					}
					fetchNextPage();
				}
			});

			if (node) observerRef.current.observe(node);
		},
		[isFetchingNextPage, fetchNextPage, hasNextPage, token],
	);

	return (
		<div className="max-w-[600px] mx-auto px-5 relative">
			<div className="w-full max-w-[470px] mx-auto">
				{isLoading ? (
					Array.from({ length: 3 }).map((_, index) => (
						/* eslint-disable-next-line react/no-array-index-key */
						<FeedCardSkeleton key={`feed-skeleton-${index}`} />
					))
				) : (
					<>
						{allRecommendPosts.map((feedCard: FeedListCardProps) => (
							<ChallengeFeedCard
								key={feedCard.postId}
								postUserId={feedCard.postUserId}
								postId={feedCard.postId}
								nickname={feedCard.nickname}
								createdAt={feedCard.createdAt}
								similarity={feedCard.similarity}
								profileImage={feedCard.profileImage}
								videoUrl={feedCard.videoUrl}
								title={feedCard.title}
								composerName={feedCard.composerName}
								likes={feedCard.likes}
								commentsCount={feedCard.commentsCount}
								content={feedCard.content}
								isLiked={feedCard.isLiked}
								isFollowing={feedCard.isFollowing}
							/>
						))}
						{allFollowPosts.map((feedCard: FeedListCardProps) => (
							<ChallengeFeedCard
								key={feedCard.postId}
								postUserId={feedCard.postUserId}
								postId={feedCard.postId}
								nickname={feedCard.nickname}
								createdAt={feedCard.createdAt}
								similarity={feedCard.similarity}
								profileImage={feedCard.profileImage}
								videoUrl={feedCard.videoUrl}
								title={feedCard.title}
								composerName={feedCard.composerName}
								likes={feedCard.likes}
								commentsCount={feedCard.commentsCount}
								content={feedCard.content}
								isLiked={feedCard.isLiked}
								isFollowing={feedCard.isFollowing}
							/>
						))}
						{hasNextPage ? (
							<div ref={loadMoreRef} className="py-4 text-center">
								{isFetchingNextPage && <FeedCardSkeleton />}
							</div>
						) : (
							<p className="py-4 text-center text-gray-500">
								더 이상 데이터가 없습니다.
							</p>
						)}
					</>
				)}
			</div>
			{token && user && <ScrollButton />}
			{showLoginDialog && (
				<LoginDialog onClose={() => setShowLoginDialog(false)} />
			)}
		</div>
	);
}
