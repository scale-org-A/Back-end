import { Link, useNavigate } from "react-router";
import { useState } from "react";
import { FaHeart, FaRegHeart } from "react-icons/fa6";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { MoreHorizontal } from "lucide-react";
import { AxiosError } from "axios";
import { FeedCommentProps } from "@/types/Feed";
import { useToast } from "@/hooks/use-toast";
import { deleteFeedCommentAPI, postFeedCommentLikeAPI } from "@/api/feed";
import useUserStore from "@/lib/store/userStore";
import {
	DropdownMenu,
	DropdownMenuContent,
	DropdownMenuItem,
	DropdownMenuTrigger,
} from "../ui/dropdown-menu";
import useAuthStore from "@/lib/store/authStore";
import { Button } from "../ui/button";
import useGoLoginPage from "@/hooks/useGoLoginPage";

export default function FeedComment({
	feedId,
	commentId,
	content,
	createdAt,
	likeCount,
	liked,
	nickname,
	profileImage,
	userId,
}: FeedCommentProps) {
	const queryClient = useQueryClient();
	const { toast } = useToast();
	const { user } = useUserStore();
	const { token } = useAuthStore();
	const navigate = useNavigate();

	const [tempLikes, setTempLikes] = useState(likeCount);
	const [isTempLiked, setIsTempLiked] = useState(liked);
	const [isDisabled, setIsDisabled] = useState(false);
	const [isOwner] = useState(user?.id === userId);

	const { mutate: feedCommentLike } = useMutation({
		mutationFn: () => postFeedCommentLikeAPI(feedId!, String(commentId!)),
		onSuccess: () => {
			const newLikeState = !isTempLiked;
			if (newLikeState) {
				setTempLikes((prev) => prev + 1);
				toast({
					title: "좋아요 성공",
					description: "댓글을 성공적으로 좋아요에 추가되었습니다.",
					variant: "success",
				});
			} else {
				setTempLikes((prev) => prev - 1);
				toast({
					title: "좋아요 취소",
					description: "댓글 좋아요가 취소되었습니다.",
					variant: "destructive",
				});
			}
			setIsTempLiked(newLikeState);
		},
		onError: (error: AxiosError) => {
			const errorMessage =
				error.status === 429
					? "너무 많이 시도하고 있어요. 2초 후에 시도해주세요!"
					: "댓글 좋아요 추가에 실패했습니다. 다시 시도해주세요.";
			toast({
				title: "좋아요 실패",
				description: errorMessage,
				variant: "destructive",
			});
		},
	});

	const { mutate: deleteComment } = useMutation({
		mutationFn: () => deleteFeedCommentAPI(feedId!, String(commentId!)),
		onSuccess: () => {
			queryClient.invalidateQueries({
				queryKey: ["getFeedDetailCommentsAPI", feedId, "comments"],
			});
			toast({
				title: "삭제 완료",
				description: "댓글이 삭제되었습니다.",
				variant: "success",
			});
		},
		onError: () => {
			toast({
				title: "삭제 실패",
				description: "댓글 삭제에 실패했습니다. 다시 시도해주세요.",
				variant: "destructive",
			});
		},
	});

	const goLoginPage = useGoLoginPage();

	const handleFeedCommentLike = () => {
		if (isDisabled) return;
		if (token) {
			setIsDisabled(true);
			feedCommentLike();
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

	return (
		<div className="flex gap-4">
			<img
				role="button"
				tabIndex={0}
				className="w-10 h-10 flex-shrink-0 rounded-full cursor-pointer"
				src={profileImage}
				alt={nickname}
				onClick={() => navigate(`/profile/${userId}`)}
				onKeyDown={(e) => {
					if (e.key === "Enter" || e.key === " ") {
						navigate(`/profile/${userId}`);
					}
				}}
			/>

			<div className="flex justify-between gap-4 flex-grow">
				<div className="flex flex-col gap-1">
					<span className="text-sm font-light text-[#888888]">
						<Link to={`/profile/${userId}`}>
							<span className="font-semibold text-[#09090B] dark:text-gray-100">
								{nickname}{" "}
							</span>
						</Link>
						{createdAt}
					</span>
					<span className="text-sm font-light dark:text-gray-300 break-words">
						{content}
					</span>
					{tempLikes > 0 && (
						<span className="text-xs font-semibold text-[#444444] dark:text-[#888888]">
							좋아요 {tempLikes}개
						</span>
					)}
				</div>
				<div className="flex items-center justify-center gap-2">
					{isTempLiked ? (
						<FaHeart
							onClick={handleFeedCommentLike}
							className="size-4 text-red-500 cursor-pointer"
						/>
					) : (
						<FaRegHeart
							onClick={handleFeedCommentLike}
							className="size-4 cursor-pointer"
						/>
					)}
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
									onClick={() => deleteComment()}
								>
									삭제
								</DropdownMenuItem>
							</DropdownMenuContent>
						</DropdownMenu>
					)}
				</div>
			</div>
		</div>
	);
}
