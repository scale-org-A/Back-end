import { Skeleton } from "@/components/ui/skeleton";

export default function FeedCommentSkeleton() {
	return (
		<div className="flex gap-4">
			{/* 아바타 자리 */}
			<Skeleton className="w-10 h-10 rounded-full" />

			<div className="flex justify-between gap-4 flex-grow">
				<div className="flex flex-col gap-1 flex-grow">
					{/* 닉네임과 생성일 자리 */}
					<Skeleton className="h-4 w-32" />
					{/* 댓글 내용 자리 */}
					<Skeleton className="h-4 w-full" />
					{/* 좋아요 수 자리 */}
					<Skeleton className="h-3 w-20" />
				</div>
				<div className="flex items-center justify-center">
					{/* 좋아요 아이콘 자리 */}
					<Skeleton className="h-5 w-5 rounded-full" />
				</div>
			</div>
		</div>
	);
}
