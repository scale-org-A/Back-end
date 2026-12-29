import { useCallback, useRef } from "react";
import { useInfiniteQuery } from "@tanstack/react-query";
import { Link } from "react-router";
import { FaArrowLeft } from "react-icons/fa";
import { getFollowingsPageAPI } from "@/api/user";
import FollowUserCard from "@/components/MyPage/FollowUserCard";
import FollowUserCardSkeleton from "@/components/MyPage/Skeleton/FollowUserCardSkeleton";

export default function MyFollowings() {
	const {
		data: allFollowingsData,
		fetchNextPage: allFetchNextPage,
		hasNextPage: allHasNextPage,
		isFetchingNextPage: allIsFetchingNextPage,
		isLoading,
	} = useInfiniteQuery({
		queryKey: ["getAllFollowings"],
		queryFn: ({ pageParam = 0 }) => getFollowingsPageAPI(pageParam),
		initialPageParam: 0,
		getNextPageParam: (lastPage) => {
			if (lastPage.users.length === 0) return undefined;
			return lastPage.maxId;
		},
	});

	const observerRef = useRef<IntersectionObserver | null>(null);
	const loadMoreRef = useCallback(
		(node: HTMLElement | null) => {
			if (allIsFetchingNextPage) return;
			if (observerRef.current) observerRef.current.disconnect();

			observerRef.current = new IntersectionObserver((entries) => {
				if (entries[0].isIntersecting && allHasNextPage) {
					allFetchNextPage();
				}
			});

			if (node) observerRef.current.observe(node);
		},
		[allIsFetchingNextPage, allFetchNextPage, allHasNextPage],
	);

	// 최종 배열
	const allFollowings = allFollowingsData?.pages.flatMap((p) => p.users) || [];
	const totalCount = allFollowingsData?.pages?.[0].totalCount;

	return (
		<div className="flex flex-col px-5">
			<div className="relative flex justify-center items-center my-5">
				<Link to="/auth/mypage">
					<FaArrowLeft className="absolute size-4 left-0 top-[6px] dark:text-gray-400" />
				</Link>
				<span className="text-lg">
					팔로잉 <span className="font-bold">{totalCount}</span>
				</span>
			</div>
			<div className="flex flex-col">
				{/* eslint-disable no-nested-ternary */}
				{isLoading ? (
					<div className="flex flex-col gap-3">
						{Array.from({ length: 3 }).map((_, index) => (
							/* eslint-disable react/no-array-index-key */
							<FollowUserCardSkeleton key={`skeleton${index}`} />
						))}
					</div>
				) : allFollowings.length === 0 ? (
					<div className="py-4 text-center text-gray-500">
						팔로잉이 없습니다.
					</div>
				) : (
					allFollowings?.map((user) => (
						<FollowUserCard key={user.id} user={user} isFollowing />
					))
				)}
			</div>
			{allHasNextPage && (
				<div ref={loadMoreRef} className="py-4 text-center">
					{allIsFetchingNextPage && (
						<div className="flex flex-col gap-3">
							{Array.from({ length: 3 }).map((_, index) => (
								/* eslint-disable react/no-array-index-key */
								<FollowUserCardSkeleton key={`skeleton${index}`} />
							))}
						</div>
					)}
				</div>
			)}
		</div>
	);
}
