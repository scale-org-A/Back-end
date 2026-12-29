import { Skeleton } from "@/components/ui/skeleton";

export default function SearchRankCardSkeleton() {
	return (
		<div className="flex py-2 h-20">
			{/* Rank 영역 */}
			<div className="flex w-[30px] items-center justify-center">
				<Skeleton className="w-6 h-4" />
			</div>
			{/* 이미지 영역 */}
			<div className="flex items-center justify-center">
				<Skeleton className="w-16 h-16 rounded-2xl" />
			</div>
			{/* 텍스트 및 기타 정보 영역 */}
			<div className="flex flex-col flex-1 gap-1 ml-3">
				{/* Composer + Song */}
				<Skeleton className="w-3/4 h-4" />
				{/* 좋아요 및 난이도/유사도 */}
				<div className="flex items-center gap-2">
					<div className="flex items-center gap-0.5">
						{/* 하트 아이콘 */}
						<Skeleton className="w-3 h-3 rounded-full" />
						{/* 좋아요 숫자 */}
						<Skeleton className="w-6 h-3" />
					</div>
					<div className="flex items-center justify-between flex-grow">
						{/* 난이도 표시 */}
						<Skeleton className="w-16 h-4 rounded-2xl" />
						{/* 유사도 표시 (존재할 경우) */}
						<Skeleton className="w-10 h-4 rounded-2xl" />
					</div>
				</div>
				{/* 악기 및 무드 태그 */}
				<div className="flex gap-2">
					<Skeleton className="w-10 h-3" />
					<Skeleton className="w-10 h-3" />
				</div>
			</div>
		</div>
	);
}
