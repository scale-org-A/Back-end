import { useMutation, useQueryClient } from "@tanstack/react-query";
import { AxiosError } from "axios";
import { useState } from "react";
import { FaHeart, FaRegComment, FaRegHeart } from "react-icons/fa6";
import { Link, useNavigate } from "react-router";
import { MoreHorizontal } from "lucide-react";
import { FeedDetailCardProps } from "@/types/Feed";
import formattedDate from "./formattedDate";
import useFeedLike from "@/hooks/useFeedLike";
import useAuthStore from "@/lib/store/authStore";
import { useToast } from "@/hooks/use-toast";
import { Button } from "../ui/button";
import useGoLoginPage from "@/hooks/useGoLoginPage";
import useUserFollow from "@/hooks/useUserFollow";
import useUserUnFollow from "@/hooks/useUserUnFollow";
import {
	DropdownMenu,
	DropdownMenuContent,
	DropdownMenuItem,
	DropdownMenuTrigger,
} from "../ui/dropdown-menu";
import FeedEditDialog from "@/components/Feed/FeedEditDialog";
import FeedDeleteDialog from "@/components/Feed/FeedDeleteDialog";
import useUserStore from "@/lib/store/userStore";
import { deleteFeedContentAPI, editFeedContentAPI } from "@/api/feed";

interface EditFeedPayload {
	newContent: string;
	newIsVisible: boolean;
}

export default function FeedDetailCard({ feedDetail }: FeedDetailCardProps) {
	const { token } = useAuthStore();
	const { toast } = useToast();
	const { user } = useUserStore();
	const navigate = useNavigate();
	const queryClient = useQueryClient();

	const [tempLikes, setTempLikes] = useState(feedDetail.likes);
	const [isTempLiked, setIsTempLiked] = useState(feedDetail.isLiked);
	const [isDisabled, setIsDisabled] = useState(false);
	const [isTempFollowing, setIsTempFollowing] = useState(
		feedDetail.isFollowing,
	);

	const [isOwner] = useState(user?.id === feedDetail.postUserId);
	const [isEditDialogOpen, setIsEditDialogOpen] = useState(false);
	const [isDeleteDialogOpen, setIsDeleteDialogOpen] = useState(false);
	const [feedContent, setFeedContent] = useState(feedDetail.content);
	const [feedVisibility, setFeedVisibility] = useState(feedDetail.isVisible);

	const { mutate: likeFeed } = useFeedLike(String(feedDetail.postId));
	const { mutate: userFollow } = useUserFollow(feedDetail.postUserId);
	const { mutate: userUnFollow } = useUserUnFollow(feedDetail.postUserId);

	// 피드 수정 mutation
	const { mutate: editFeedContentMutate } = useMutation({
		mutationKey: ["editFeedContent", feedDetail.postId],
		mutationFn: ({ newContent, newIsVisible }: EditFeedPayload) =>
			editFeedContentAPI(feedDetail.postId, newContent, newIsVisible),
		onSuccess: (data) => {
			toast({
				title: "피드 수정 성공",
				description: "피드가 성공적으로 수정되었습니다.",
				variant: "success",
			});
		},
		onError: (error: AxiosError) => {
			toast({
				title: "피드 수정 실패",
				description: "피드 수정 실패했습니다.",
				variant: "destructive",
			});
		},
	});

	// 피드 삭제 mutation
	const { mutate: deleteFeed } = useMutation({
		mutationKey: ["deleteFeed", feedDetail.postId],
		mutationFn: () => deleteFeedContentAPI(feedDetail.postId),
		onSuccess: (data) => {
			toast({
				title: "피드 삭제 성공",
				description: "피드가 성공적으로 삭제되었습니다.",
				variant: "success",
			});
			queryClient.removeQueries({
				queryKey: ["getFeedDetailAPI", feedDetail.postId],
			});
			navigate("/feed");
		},
		onError: (error: AxiosError) => {
			toast({
				title: "피드 삭제 실패",
				description: "피드 삭제 실패했습니다.",
				variant: "destructive",
			});
		},
	});
	const goLoginPage = useGoLoginPage();

	const handleLikeFeed = () => {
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

	/* eslint-disable @typescript-eslint/no-explicit-any */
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

	const handleFeedUpdate = (newContent: string, newIsVisible: boolean) => {
		editFeedContentMutate({ newContent, newIsVisible });
		setFeedContent(newContent);
		setFeedVisibility(newIsVisible);
		setIsEditDialogOpen(false);
	};

	const handleFeedDelete = () => {
		deleteFeed();
		setIsDeleteDialogOpen(false);
	};

	return (
		<div className="flex flex-col gap-3">
			<div className="flex gap-3 px-5">
				<Link to={`/profile/${feedDetail.postUserId}`}>
					<img
						className="w-10 h-10 rounded-full"
						src={feedDetail.profileImage}
						alt={feedDetail.nickname}
					/>
				</Link>
				<div className="flex flex-grow justify-between items-center">
					<div className="flex flex-col">
						<span className="text-sm font-medium">
							<Link to={`/profile/${feedDetail.postUserId}`}>
								{feedDetail.nickname}
							</Link>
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
						{feedDetail.song && (
							<Link
								to={`/challenge/${feedDetail.song.songId}`}
								onClick={(e) => e.stopPropagation()}
								className="text-xs font-medium text-[#555555] dark:text-gray-400 hover:text-[#14B8CF] dark:hover:text-[#14B8CF] transition-colors"
							>
								{feedDetail.song.composer} - {feedDetail.song.title}
							</Link>
						)}
					</div>
					{feedDetail.similarity && (
						<span className="flex-shrink-0 h-7 bg-[#14B8CF] dark:bg-[#0288a6] px-1.5 rounded-2xl text-white text-sm font-base leading-7">
							🎵 {feedDetail.similarity}%
						</span>
					)}
				</div>
			</div>
			<div className="w-full flex items-center bg-black">
				{/* eslint-disable jsx-a11y/media-has-caption */}
				<video className="w-full" controls>
					<source src={feedDetail.videoUrl} type="video/mp4" />
					동영상을 지원하지 않는 브라우저입니다.
				</video>
			</div>
			<div className="flex justify-between px-5">
				<div className="flex gap-3.5">
					<div className="flex gap-2.5">
						{isTempLiked ? (
							<FaHeart
								onClick={handleLikeFeed}
								className="size-6 text-[#FF6F61] cursor-pointer"
							/>
						) : (
							<FaRegHeart
								onClick={handleLikeFeed}
								className="size-6 cursor-pointer"
							/>
						)}

						<p className="font-semibold">{tempLikes}</p>
					</div>
					<div className="flex gap-2.5">
						<FaRegComment className="size-6" />
						<p className="font-semibold">{feedDetail.commentsCount}</p>
					</div>
				</div>

				{isOwner && (
					<DropdownMenu>
						<DropdownMenuTrigger asChild>
							<button
								type="button"
								className="p-1 text-gray-600 hover:text-gray-800 dark:hover:text-gray-200 bg-white dark:bg-gray-800"
							>
								<MoreHorizontal className="size-4" />
							</button>
						</DropdownMenuTrigger>
						<DropdownMenuContent align="end" side="bottom">
							<DropdownMenuItem
								className="justify-center"
								onClick={() => setIsEditDialogOpen(true)}
							>
								수정
							</DropdownMenuItem>
							<DropdownMenuItem
								className="justify-center"
								onClick={() => setIsDeleteDialogOpen(true)}
							>
								삭제
							</DropdownMenuItem>
						</DropdownMenuContent>
					</DropdownMenu>
				)}

				{isEditDialogOpen && (
					<FeedEditDialog
						key={`${feedDetail.content}-${feedDetail.isVisible}`}
						isOpen={isEditDialogOpen}
						onCancel={() => setIsEditDialogOpen(false)}
						onConfirm={handleFeedUpdate}
						currentContent={feedContent}
						currentIsVisible={feedVisibility}
					/>
				)}

				{isDeleteDialogOpen && (
					<FeedDeleteDialog
						isOpen={isDeleteDialogOpen}
						onCancel={() => setIsDeleteDialogOpen(false)}
						onConfirm={handleFeedDelete}
					/>
				)}
			</div>
			<span className="text-sm font-medium px-5">
				{feedDetail.nickname}
				<span className="font-light text-[#444444] dark:text-gray-400">
					{" "}
					{feedContent}
				</span>
			</span>
			<span className="text-sm font-medium text-[#888888] px-5">
				<Link to={`/feed/${feedDetail.postId}/comments`}>
					{feedDetail.commentsCount > 0
						? `댓글 ${feedDetail.commentsCount}개 모두 보기`
						: "댓글 0개"}
				</Link>
			</span>

			<span className="text-xs font-medium text-[#888888] px-5">
				{formattedDate(feedDetail.createdAt)}
			</span>
		</div>
	);
}
