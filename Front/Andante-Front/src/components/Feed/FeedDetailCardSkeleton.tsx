import { Skeleton } from "@/components/ui/skeleton";

export default function FeedDetailCardSkeleton() {
	return (
		<div className="flex flex-col gap-3">
			{/* 상단 프로필 및 정보 영역 */}
			<div className="flex gap-3 px-5">
				<Skeleton className="w-10 h-10 rounded-full" />
				<div className="flex flex-grow justify-between items-center">
					<div className="flex flex-col gap-1">
						<Skeleton className="w-24 h-4" />
						<Skeleton className="w-40 h-3" />
					</div>
					<Skeleton className="w-12 h-7 rounded-2xl" />
				</div>
			</div>
			{/* 썸네일 이미지 영역 (최대 너비 600px) */}
			<div className="flex items-center">
				<Skeleton className="w-[600px] h-[585px] rounded" />
			</div>
			{/* 좋아요 및 댓글 영역 */}
			<div className="flex gap-3.5 px-5">
				<div className="flex gap-2.5 items-center">
					<Skeleton className="w-6 h-6" />
					<Skeleton className="w-8 h-4" />
				</div>
				<div className="flex gap-2.5 items-center">
					<Skeleton className="w-6 h-6" />
					<Skeleton className="w-8 h-4" />
				</div>
			</div>
			{/* 댓글 내용 영역 */}
			<div className="px-5">
				<Skeleton className="w-40 h-4 mb-5" />
				<Skeleton className="w-56 h-4" />
			</div>
			{/* 댓글 보기 링크 영역 */}
			<div className="px-5">
				<Skeleton className="w-32 h-4" />
			</div>
			{/* 날짜 영역 */}
			<div className="px-5">
				<Skeleton className="w-16 h-3" />
			</div>
		</div>
	);
}
