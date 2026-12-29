import { useState } from "react";
import { FaArrowAltCircleRight } from "react-icons/fa";
import { Link, useNavigate, useParams } from "react-router";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { FeedComment, formattedDate } from "@/components/Feed";
import { Input } from "@/components/ui/input";
import { Skeleton } from "@/components/ui/skeleton";
import FeedCommentSkeleton from "@/components/Feed/FeedCommentSkeleton";
import { getFeedDetailCommentsAPI, postFeedCommentAPI } from "@/api/feed";
import { FeedDetailCommentsAPIResponse } from "@/types/Feed";
import useUserStore from "@/lib/store/userStore";
import { useToast } from "@/hooks/use-toast";
import useAuthStore from "@/lib/store/authStore";
import { Button } from "@/components/ui/button";

export default function FeedCommentList() {
	const { feedId } = useParams<{ feedId: string }>();
	const navigate = useNavigate();
	const { token } = useAuthStore();
	const { user } = useUserStore();
	const queryClient = useQueryClient();
	const [newComment, setNewComment] = useState("");
	const { toast } = useToast();

	const {
		data: feedDetailCommentsData,
		isLoading: isFeedDetailCommentsLoading,
	} = useQuery<FeedDetailCommentsAPIResponse>({
		queryKey: ["getFeedDetailCommentsAPI", feedId, "comments"],
		queryFn: () => getFeedDetailCommentsAPI(feedId!),
		staleTime: 3000 * 60 * 5,
		enabled: !!feedId,
	});

	const { mutate: postComment, isPending: isPosting } = useMutation({
		mutationFn: (content: string) => {
			if (!feedId) throw new Error("feedId가 없습니다.");
			return postFeedCommentAPI(feedId, content);
		},
		onSuccess: (data) => {
			// 새 댓글이 성공적으로 등록되었으므로 목록을 다시 불러옴
			queryClient.invalidateQueries({
				queryKey: ["getFeedDetailCommentsAPI", feedId, "comments"],
			});
			// 입력창 비우기
			setNewComment("");
			toast({
				title: "댓글 성공",
				description: "댓글을 성공적으로 리스트에 추가되었습니다.",
				variant: "success",
			});
		},
		onError: (error) => {
			toast({
				title: "댓글 실패",
				description: "댓글 달기에 실패했습니다.",
				variant: "destructive",
			});
		},
	});

	if (!feedId) {
		navigate("/error");
	}

	if (!feedDetailCommentsData) {
		return (
			<div className="flex flex-col ">
				<div className="flex py-5 border-b dark:border-b-gray-600 gap-4 px-5">
					{/* 아바타 자리 */}
					<Skeleton className="w-10 h-10 rounded-full" />

					{/* 텍스트 영역 자리 */}
					<div className="flex flex-col gap-1 flex-1">
						{/* 댓글 내용 자리 (긴 텍스트 블록) */}
						<Skeleton className="h-4 w-full" />
						{/* 날짜 자리 (짧은 텍스트 블록) */}
						<Skeleton className="h-3 w-1/3" />
					</div>
				</div>
				<div className="flex flex-col gap-5 p-5">
					{Array.from({ length: 3 }).map((_, index) => (
						/* eslint-disable react/no-array-index-key */
						<FeedCommentSkeleton key={`feed-comment-skeleton-${index}`} />
					))}
				</div>
			</div>
		);
	}
	return (
		<div className="flex flex-col pb-32">
			<div className="flex py-5 border-b dark:border-b-gray-600 gap-4 px-5">
				<img
					className="w-10 h-10 rounded-full"
					src={feedDetailCommentsData.postUserProfileImage}
					alt={feedDetailCommentsData.postUserNickname}
				/>
				<div className="flex flex-col gap-1">
					<span className="text-sm font-light dark:text-gray-300">
						<span className="font-semibold dark:text-gray-100">
							{feedDetailCommentsData.postUserNickname}{" "}
						</span>
						{feedDetailCommentsData.postContent}
					</span>
					<span className="text-xs font-medium text-[#888888]">
						{formattedDate(feedDetailCommentsData.postCreatedAt)}
					</span>
				</div>
			</div>
			<div className="flex flex-col gap-5 p-5">
				{feedDetailCommentsData.comments.length > 0 ? (
					feedDetailCommentsData.comments.map((comment) => (
						<FeedComment
							key={comment.commentId}
							feedId={feedId}
							commentId={comment.commentId}
							content={comment.content}
							createdAt={formattedDate(comment.createdAt)}
							likeCount={comment.likeCount}
							liked={comment.liked}
							nickname={comment.nickname}
							profileImage={comment.profileImage}
							userId={comment.userId}
						/>
					))
				) : (
					<span className="mx-auto py-5">
						댓글이 없습니다. 댓글을 작성해 주세요!
					</span>
				)}
			</div>
			<div
				className={`fixed bottom-0 w-full max-w-[600px] h-[60px] bg-white dark:bg-gray-800 px-5 py-2.5 flex items-center border-t dark:border-t-gray-600 gap-4 ${
					!(token && user) && "justify-center"
				}
				`}
			>
				{token && user ? (
					<>
						<img
							className="w-10 h-10 rounded-full"
							src={user?.imgURL}
							alt={user?.nickname}
						/>
						<div className="flex flex-1">
							<Input
								className={`p-2 border rounded focus:outline-none transition-colors duration-300 ${
									newComment.length === 50
										? "border-red-500"
										: "border-gray-300"
								}`}
								placeholder="댓글 달기..."
								value={newComment}
								onChange={(e) => setNewComment(e.target.value)}
								maxLength={50}
							/>
							<span className="text-right text-xs text-gray-500 mt-1">
								{newComment.length} / 50
							</span>
						</div>
						<FaArrowAltCircleRight
							onClick={() => {
								if (newComment.trim() === "") return;
								postComment(newComment);
							}}
							className={`size-7 cursor-pointer ${
								isPosting ? "text-gray-300" : "text-[#555555]"
							}`}
						/>
					</>
				) : (
					<>
						<span>로그인 후 이용 가능합니다.</span>
						<Button
							asChild
							className="w-16 rounded-[8px] h-8 mt-1 bg-[#14B8CF] hover:bg-[#14B8CF]"
						>
							<Link to="/auth/login">로그인</Link>
						</Button>
					</>
				)}
			</div>
		</div>
	);
}
