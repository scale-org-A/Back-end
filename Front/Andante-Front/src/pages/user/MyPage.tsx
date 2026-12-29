import { Link } from "react-router";
import { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { AxiosError } from "axios";
import { MyPagePostCard, MyTabButton } from "@/components/MyPage";
import MyProfileCard from "@/components/MyPage/MyProfileCard";
import ProfileChangeDialog from "@/components/MyPage/ProfileChangeDialog";
import { getMyPageProfileAPI, updateProfileAPI } from "@/api/user";
import { MyFeedsAPIResponse } from "@/types/MyPage";
import MyProfileSectionSkeleton from "@/components/MyPage/Skeleton/MyProfileSectionSkeleton";
import {
	getBookMarkedChallengeAPI,
	getLikedPostAPI,
	getMyPostAPI,
} from "@/api/myPagePost";
import {
	ChallengeCardProps,
	ChallengePageAPIResponse,
} from "@/types/Challenge";
import { ChallengeCard } from "@/components/Challenge";
import { getMyChallengingAPI } from "@/api/challenge";
import { MyMainProfileReponse } from "@/types/User";
import useUserStore from "@/lib/store/userStore";
import { useToast } from "@/hooks/use-toast";
import { getPresignedUrlAPI, uploadFileToS3 } from "@/api/upload";
import { Button } from "@/components/ui/button";

export default function MyPage() {
	const { user, setUser } = useUserStore();
	const { toast } = useToast();
	const queryClient = useQueryClient();

	const { data, isLoading } = useQuery<MyMainProfileReponse>({
		queryKey: ["MyPageProfile"],
		queryFn: getMyPageProfileAPI,
	});

	const [selectTab, setSelectTab] = useState("내가 올린 영상");

	const selectPostsAPI = async (tab: string) => {
		switch (tab) {
			case "내가 올린 영상":
				return getMyPostAPI();
			case "좋아요한 영상":
				return getLikedPostAPI();
			case "진행중인 챌린지":
				return getMyChallengingAPI();
			case "북마크한 챌린지":
				return getBookMarkedChallengeAPI();
			default:
				throw new Error(`Invalid tab: ${tab}`);
		}
	};

	const { data: cardData, isLoading: isCardLoding } = useQuery<
		MyFeedsAPIResponse | ChallengeCardProps[] | ChallengePageAPIResponse
	>({
		queryKey: ["card", selectTab],
		queryFn: () => selectPostsAPI(selectTab),
	});

	// Mutation: 프로필 업데이트 API 호출
	const { mutate: updateProfile } = useMutation({
		mutationKey: [updateProfileAPI, user?.id],
		mutationFn: ({
			nickname,
			image_path,
		}: {
			nickname: string;
			image_path: string;
		}) => updateProfileAPI(nickname, image_path),
		onSuccess: (
			_: unknown,
			variables: { nickname: string; image_path: string },
		) => {
			toast({
				title: "프로필 업데이트 성공",
				description: "프로필 수정에 성공였습니다.",
				variant: "success",
			});
			setUser({
				id: user?.id ?? 0,
				imgURL: variables.image_path,
				nickname: variables.nickname,
			});

			queryClient.invalidateQueries({ queryKey: ["MyPageProfile"] });
		},
		onError: (error: AxiosError) => {
			toast({
				title: "프로필 업데이트 실패",
				description: "프로필 업데이트에 실패했습니다.",
				variant: "destructive",
			});
		},
	});

	const [isDialogOpen, setIsDialogOpen] = useState(false);

	const handleDialogCancel = () => {
		setIsDialogOpen(false);
	};
	const handleDialogOpen = () => {
		setIsDialogOpen(true);
	};

	return (
		<div className="relative">
			{isLoading ? (
				<MyProfileSectionSkeleton />
			) : (
				data && (
					<>
						<MyProfileCard
							userId={data.userId}
							email={data.email}
							nickname={data.nickname}
							imgUrl={data.img_Url}
							followees={data.followees}
							followings={data.followings}
							total_Likes={data.total_Likes}
							level={data.level}
							nowLevelExp={data.nowLevelExp}
							nowLevelMaxExp={data.nowLevelMaxExp}
							streaksSummaryDTO={data.streaksSummaryDTO}
							myBadgeDTO={data.myBadgeDTO}
							onClick={handleDialogOpen}
						/>
						{data.userId === user?.id && (
							<section className="grid grid-cols-4 divide-x divide-gray-300 justify-center pb-6">
								<MyTabButton
									name="내가 올린 영상"
									isActive={selectTab === "내가 올린 영상"}
									onClick={() => setSelectTab("내가 올린 영상")}
								/>
								<MyTabButton
									name="좋아요한 영상"
									isActive={selectTab === "좋아요한 영상"}
									onClick={() => setSelectTab("좋아요한 영상")}
								/>
								<MyTabButton
									name="진행중인 챌린지"
									isActive={selectTab === "진행중인 챌린지"}
									onClick={() => setSelectTab("진행중인 챌린지")}
								/>
								<MyTabButton
									name="북마크한 챌린지"
									isActive={selectTab === "북마크한 챌린지"}
									onClick={() => setSelectTab("북마크한 챌린지")}
								/>
							</section>
						)}

						{(selectTab === "내가 올린 영상" ||
							selectTab === "좋아요한 영상") &&
							(cardData?.posts && cardData.posts.length > 0 ? (
								<div className="grid grid-cols-[repeat(auto-fill,_minmax(180px,_1fr))] gap-[10px] px-5 pb-5">
									{cardData.posts.map((post) => {
										if ("postId" in post) {
											return (
												<MyPagePostCard
													key={post.postId}
													postId={post.postId}
													posterUrl={post.posterUrl}
													likes={post.likes}
													commentsCount={post.commentsCount}
												/>
											);
										}
										return null;
									})}
								</div>
							) : (
								<div className="flex flex-col items-center justify-center gap-2 py-10">
									<span className="text-sm">
										영상이 없습니다.
										<br />
									</span>
									<Button
										asChild
										className="p-3 rounded-[8px]mt-1 bg-[#14B8CF] hover:bg-[#14B8CF]"
									>
										<Link to="/feed">바로가기</Link>
									</Button>
								</div>
							))}

						{(selectTab === "진행중인 챌린지" ||
							selectTab === "북마크한 챌린지") &&
							(cardData?.challenges && cardData.challenges.length > 0 ? (
								<div className="grid grid-cols-[repeat(auto-fill,_minmax(180px,_1fr))] gap-[10px] px-5 pb-5">
									{cardData.challenges.map((challenge) => {
										if ("challengeId" in challenge) {
											return (
												<ChallengeCard
													key={challenge.challengeId}
													challengeId={challenge.challengeId}
													challengeTitle={challenge.challengeTitle}
													likes={challenge.likes}
													url={challenge.url}
													isLiked={challenge.isLiked}
													similarity={challenge.maxSimilarity}
													song={challenge.song}
													challengeImgUrl={challenge.challengeImgUrl}
												/>
											);
										}
										return null;
									})}
								</div>
							) : (
								<div className="flex flex-col items-center justify-center gap-2 py-10">
									<span className="text-sm">
										챌린지가 없습니다.
										<br />
									</span>
									<Button
										asChild
										className="p-3 rounded-[8px]mt-1 bg-[#14B8CF] hover:bg-[#14B8CF]"
									>
										<Link to="/challenge">바로가기</Link>
									</Button>
								</div>
							))}
						<ProfileChangeDialog
							isOpen={isDialogOpen}
							onCancel={handleDialogCancel}
							onConfirm={(newNickname, newImgFile) => {
								if (newImgFile) {
									// 1번 요청: 프리사인 URL 요청
									/* eslint-disable arrow-body-style */
									getPresignedUrlAPI({
										contentType: newImgFile.type,
										contentLength: newImgFile.size,
									})
										.then(({ presignedUrl, fileUrl }) => {
											// 2번 요청: S3 업로드
											return uploadFileToS3(newImgFile, presignedUrl).then(
												() => {
													return fileUrl;
												},
											);
										})
										.then((uploadedFileUrl) => {
											// 프로필 업데이트 API 호출 (업로드 완료된 fileUrl 사용)
											updateProfile({
												nickname: newNickname,
												image_path: uploadedFileUrl,
											});
										})
										.catch((error) => {
											toast({
												title: "파일 업로드 실패",
												description: error.message,
												variant: "destructive",
											});
										});
								} else {
									// 파일 선택이 없으면 기존 이미지 URL 사용
									updateProfile({
										nickname: newNickname,
										image_path: data.img_Url,
									});
								}
								setIsDialogOpen(false);
							}}
							currentNickname={data.nickname}
							currentImgUrl={data.img_Url}
						/>
					</>
				)
			)}
		</div>
	);
}
