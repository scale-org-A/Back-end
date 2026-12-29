import { useNavigate, useParams } from "react-router";
import { useQuery } from "@tanstack/react-query";
import { useState, useEffect } from "react";
import { MyMainProfileReponse } from "@/types/User";
import { getAnotherUserProfileAPI } from "@/api/user";
import MyProfileSectionSkeleton from "@/components/MyPage/Skeleton/MyProfileSectionSkeleton";
import {
	MyBadgeList,
	MyInfo,
	MyJindoList,
	MyPagePostCard,
	MyRecordButtonSkeleton,
} from "@/components/MyPage";
import MyJindoSklelton from "@/components/MyPage/Skeleton/MyJindoSkeleton";
import MyTabButtonSkeleton from "@/components/MyPage/Skeleton/MyTabButtonSkeleton";
import MyPagePostCardSkeleton from "@/components/MyPage/Skeleton/MyPagePostCardSkeleton";
import MyProfileImg from "@/components/MyPage/MyProfileImg";
import { Button } from "@/components/ui/button";
import ExpBar from "@/components/Profile/ExpBar";
import { getAnotherUserPostAPI } from "@/api/myPagePost";
import { MyFeedsAPIResponse } from "@/types/MyPage";
import useUserFollow from "@/hooks/useUserFollow";
import useUserUnFollow from "@/hooks/useUserUnFollow";
import useAuthStore from "@/lib/store/authStore";
import { useToast } from "@/hooks/use-toast";
import useGoLoginPage from "@/hooks/useGoLoginPage";
import useUserStore from "@/lib/store/userStore";

export default function UserProfile() {
	const { user } = useUserStore();
	const { userId } = useParams<{ userId: string }>();
	const navigate = useNavigate();

	const { data, isLoading } = useQuery<MyMainProfileReponse>({
		queryKey: ["anotherUserProfile"],
		queryFn: () => getAnotherUserProfileAPI(Number(userId)),
	});

	const { data: userFeedData, isLoading: isUserFeedLoading } =
		useQuery<MyFeedsAPIResponse>({
			queryKey: ["anotherUserFeed"],
			queryFn: () => getAnotherUserPostAPI(Number(userId)),
		});

	const { token } = useAuthStore();
	const { toast } = useToast();
	const goLoginPage = useGoLoginPage();

	// 팔로우 상태와 버튼 비활성화 상태를 관리하는 상태
	const [isTempFollowing, setIsTempFollowing] = useState(false);
	const [isDisabled, setIsDisabled] = useState(false);
	/* eslint-disable eqeqeq */
	const [isOwner] = useState(user?.id == userId);

	// 팔로우/언팔로우 훅 사용 (userId를 기반으로 처리)
	const { mutate: userFollow } = useUserFollow(Number(userId));
	const { mutate: userUnFollow } = useUserUnFollow(Number(userId));

	// 데이터 로드 후 초기 팔로우 상태 설정 (API 응답에 isFollowing이 포함되어 있다고 가정)
	useEffect(() => {
		if (data?.isFollowing) {
			setIsTempFollowing(data.isFollowing);
		}
	}, [data]);

	useEffect(() => {
		if (isOwner) {
			navigate("/auth/mypage");
		}
	}, [userId, isOwner, navigate]);

	const handleUserFollow = (e: React.MouseEvent<HTMLButtonElement>) => {
		e.preventDefault();
		e.stopPropagation();
		if (isDisabled) return;
		if (token) {
			setIsDisabled(true);
			userFollow(undefined, {
				onSuccess: () => {
					toast({
						title: "팔로우 성공",
						description: "팔로우에 추가되었습니다.",
						variant: "success",
					});
					setIsTempFollowing(true);
				},
			});
			setTimeout(() => {
				setIsDisabled(false);
			}, 2000);
		} else {
			toast({
				title: "팔로우 실패",
				description: "로그인 후 이용해주시기 바랍니다.",
				variant: "destructive",
				action: (
					<Button variant="link" onClick={goLoginPage}>
						로그인
					</Button>
				),
			});
		}
	};

	const handleUserUnFollow = (e: React.MouseEvent<HTMLButtonElement>) => {
		e.preventDefault();
		e.stopPropagation();
		if (isDisabled) return;
		if (token) {
			setIsDisabled(true);
			userUnFollow(undefined, {
				onSuccess: () => {
					toast({
						title: "팔로우 취소",
						description: "팔로우가 취소되었습니다.",
						variant: "destructive",
					});
					setIsTempFollowing(false);
				},
			});
			setTimeout(() => {
				setIsDisabled(false);
			}, 2000);
		} else {
			toast({
				title: "팔로우 취소 실패",
				description: "로그인 후 이용해주시기 바랍니다.",
				variant: "destructive",
				action: (
					<Button variant="link" onClick={goLoginPage}>
						로그인
					</Button>
				),
			});
		}
	};

	return (
		<div className="relative">
			{isLoading ? (
				<>
					<MyProfileSectionSkeleton />
					<MyRecordButtonSkeleton />
					<MyJindoSklelton />
					<MyTabButtonSkeleton />
					<MyPagePostCardSkeleton />
				</>
			) : (
				data && (
					<section className="flex flex-col gap-5 p-5">
						<section className="flex flex-row items-center gap-5">
							<MyProfileImg img={data.img_Url} />

							<section className="flex flex-col flex-grow">
								<section className="flex flex-wrap justify-between ">
									<section className="flex flex-wrap gap-1 items-center pb-3">
										<h2 className="text-2xl font-bold">{data.nickname}</h2>
										{/* 현재 사용자가 해당 프로필의 소유자가 아닐 경우에만 팔로우/언팔로우 버튼을 렌더링 */}
										{/* eslint-disable react/jsx-no-useless-fragment */}
										{!isOwner && (
											<>
												{isTempFollowing ? (
													<Button
														onClick={handleUserUnFollow}
														className="h-5 px-1.5 rounded-2xl bg-gray-200 text-gray-700 text-xs font-medium leading-5"
													>
														팔로잉 중
													</Button>
												) : (
													<Button
														onClick={handleUserFollow}
														className="h-5 px-1.5 rounded-2xl bg-gray-900 text-gray-100 text-xs font-medium leading-5"
													>
														+ 팔로우
													</Button>
												)}
											</>
										)}
									</section>
									<section className="bg-[#1BD8F2] px-4 h-7 flex items-center justify-center rounded-2xl text-white mb-2 text-sm dark:bg-[#0288a6]">
										Level {data.level}
									</section>
								</section>
								<section className="flex items-center justify-center gap-6">
									<MyInfo content={data.followees} title="팔로워" />
									<MyInfo content={data.followings} title="팔로잉" />
									<MyInfo content={data.total_Likes} title="총 좋아요" />
								</section>
							</section>
						</section>

						<section className="flex flex-col justify-center items-center">
							<ExpBar
								nowLevelExp={data.nowLevelExp}
								nowLevelMaxExp={data.nowLevelMaxExp}
								myPage
							/>
						</section>

						<section className="flex flex-col gap-5">
							<MyJindoList jindoList={data.streaksSummaryDTO} isOwner />
							<MyBadgeList myBadges={data.myBadgeDTO} isOwner />
						</section>

						<div className="grid grid-cols-[repeat(auto-fill,_minmax(180px,_1fr))] gap-[10px]">
							{userFeedData &&
								userFeedData?.posts.length > 0 &&
								userFeedData?.posts.map((post) => (
									<MyPagePostCard
										key={post.postId}
										postId={post.postId}
										posterUrl={post.posterUrl}
										likes={post.likes}
										commentsCount={post.commentsCount}
									/>
								))}
						</div>
					</section>
				)
			)}
		</div>
	);
}
