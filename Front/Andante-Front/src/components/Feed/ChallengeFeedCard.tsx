import { useState } from "react";
import { FaRegHeart, FaRegComment, FaHeart } from "react-icons/fa6";
import { Link } from "react-router";
import { FeedListCardProps } from "@/types/Feed";
import formattedDate from "./formattedDate";
import useFeedLike from "@/hooks/useFeedLike";
import useAuthStore from "@/lib/store/authStore";
import { useToast } from "@/hooks/use-toast";
import { Button } from "../ui/button";
import useGoLoginPage from "@/hooks/useGoLoginPage";
import useUserFollow from "@/hooks/useUserFollow";
import useUserUnFollow from "@/hooks/useUserUnFollow";
import useUserStore from "@/lib/store/userStore";
import { useQuery } from "@tanstack/react-query";
import { getChallengeByTitleAPI } from "@/api/challenge";

export default function ChallengeFeedCard({
	postId,
	nickname,
	createdAt,
	similarity,
	profileImage,
	videoUrl,
	title,
	composerName,
	likes,
	commentsCount,
	content,
	isLiked,
	isFollowing,
	postUserId,
}: FeedListCardProps) {
	const { token } = useAuthStore();
	const { toast } = useToast();
	const [tempLikes, setTempLikes] = useState(likes);
	const [isTempLiked, setIsTempLiked] = useState(isLiked);
	const [isDisabled, setIsDisabled] = useState(false);
	const [isTempFollowing, setIsTempFollowing] = useState(isFollowing);
	const { user } = useUserStore();
	const [isOwner] = useState(user?.id === postUserId);

	const { mutate: likeFeed } = useFeedLike(String(postId));

	const { mutate: userFollow } = useUserFollow(postUserId);
	const { mutate: userUnFollow } = useUserUnFollow(postUserId);

	const goLoginPage = useGoLoginPage();

	const { data: challengeData } = useQuery({
		queryKey: ["challenge", title],
		queryFn: () => getChallengeByTitleAPI(title),
		enabled: !!title,
	});

	/* eslint-disable @typescript-eslint/no-explicit-any */
	const handleLikeFeed = (e: any) => {
		e.preventDefault();
		e.stopPropagation();
		if (isDisabled) return;
		if (token) {
			setIsDisabled(true);
			const newLikeState = !isTempLiked;
			likeFeed(undefined, {
				onSuccess: () => {
					if (newLikeState) {
						setTempLikes((prev) => prev + 1);
						toast({
							title: "좋아요 성공",
							description: "피드를 성공적으로 좋아요에 추가되었습니다.",
							variant: "success",
						});
					} else {
						setTempLikes((prev) => prev - 1);
						toast({
							title: "좋아요 취소",
							description: "피드 좋아요가 취소되었습니다.",
							variant: "destructive",
						});
					}
					setIsTempLiked(newLikeState);
				},
			});
			setTimeout(() => {
				setIsDisabled(false);
			}, 2000);
		} else {
			toast({
				title: "좋아요 실패",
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

	const handleUserFollow = (e: any) => {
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
					setIsTempFollowing(!isTempFollowing);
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

	const handleUserUnFollow = (e: any) => {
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
					setIsTempFollowing(!isTempFollowing);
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

	return (
		<Link to={`/feed/${postId}`}>
			<div className="flex flex-col py-3 border-b dark:border-b-gray-600 gap-3">
				<div className="flex gap-3">
					<img
						className="w-10 h-10 rounded-full"
						src={profileImage}
						alt={nickname}
					/>
					<div className="flex flex-grow justify-between gap-1 items-center">
						<div className="flex flex-col">
							<span className="text-sm font-medium">
								{nickname}
								<span className="text-xs font-medium text-[#888888]">
									{" "}
									• {formattedDate(createdAt)}
									{!isOwner && "• "}
									{!isOwner &&
										(isTempFollowing ? (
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
										))}
								</span>
							</span>
							{title && composerName && (
								<Link
									to={`/challenge/${challengeData?.challengeId}`}
									onClick={(e) => e.stopPropagation()}
									className="text-xs font-medium text-[#555555] dark:text-gray-400 hover:text-[#14B8CF] dark:hover:text-[#14B8CF] transition-colors"
								>
									{composerName} - {title}
								</Link>
							)}
						</div>
						{similarity && (
							<span className="flex-shrink-0 h-7 bg-[#14B8CF] dark:bg-[#0288a6] px-1.5 rounded-2xl text-white text-sm font-base leading-7">
								🎵 {similarity}%
							</span>
						)}
					</div>
				</div>
				<div className="w-full h-[585px] border rounded-[8px] flex items-center bg-black">
					{/* eslint-disable jsx-a11y/media-has-caption */}
					<video
						className="w-[468px] max-h-[585px] object-contain rounded-[8px]"
						controls
					>
						<source src={videoUrl} type="video/mp4" />
						동영상을 지원하지 않는 브라우저입니다.
					</video>
				</div>
				<div className="flex gap-3.5">
					<div className="flex gap-2.5">
						{isTempLiked ? (
							<FaHeart
								onClick={handleLikeFeed}
								className="size-6 text-[#FF6F61]"
							/>
						) : (
							<FaRegHeart onClick={handleLikeFeed} className="size-6" />
						)}

						<p className="font-semibold">{tempLikes}</p>
					</div>
					<div className="flex gap-2.5">
						<FaRegComment className="size-6" />
						<p className="font-semibold">{commentsCount}</p>
					</div>
				</div>
				<span className="text-sm font-medium">
					{nickname}
					<span className="font-light text-[#444444] dark:text-gray-400">
						{" "}
						{content}
					</span>
				</span>
			</div>
		</Link>
	);
}
