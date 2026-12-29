import { Skeleton } from "@/components/ui/skeleton";

export default function FeedCardSkeleton() {
	return (
		<div className="flex flex-col py-3 border-b dark:border-b-gray-600 gap-3">
			{/* 상단 프로필 및 날짜 영역 */}
			<div className="flex gap-3">
				<Skeleton className="w-10 h-10 rounded-full" />
				<div className="flex flex-grow justify-between items-center">
					<div className="flex flex-col space-y-2">
						<Skeleton className="w-24 h-4" /> {/* 닉네임 자리 */}
						<Skeleton className="w-16 h-3" /> {/* 날짜 자리 */}
					</div>
					<Skeleton className="w-12 h-6" /> {/* 유사도 또는 기타 정보 자리 */}
				</div>
			</div>

			{/* 중앙 썸네일 영역 */}
			<Skeleton className="w-[470px] h-[585px] rounded-[8px]" />

			{/* 좋아요 및 댓글 영역 */}
			<div className="flex gap-3.5">
				<div className="flex items-center gap-2.5">
					<Skeleton className="w-6 h-6" />
					<Skeleton className="w-8 h-4" />
				</div>
				<div className="flex items-center gap-2.5">
					<Skeleton className="w-6 h-6" />
					<Skeleton className="w-8 h-4" />
				</div>
			</div>

			{/* 하단 댓글 영역 */}
			<Skeleton className="w-32 h-4" />
		</div>
	);
}
