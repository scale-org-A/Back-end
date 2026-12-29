import { Skeleton } from "@/components/ui/skeleton";
/* eslint-disable react/no-array-index-key */
export default function ChallengeSimilaritySkeleton() {
	return (
		<div className="flex flex-col gap-3">
			{/* 제목 영역 */}
			<Skeleton className="w-full h-8" />
			{/* 유사도 카드 영역 */}
			<div className="flex flex-col gap-3 rounded bg-[#F7F7F7] p-3">
				{Array.from({ length: 3 }).map((_, idx) => (
					<Skeleton key={idx} className="w-full h-12 rounded" />
				))}
			</div>
			{/* 하단 전체보기 영역 */}
			<div className="flex justify-between items-center">
				<Skeleton className="w-32 h-6" />
				<Skeleton className="w-16 h-6" />
			</div>
			{/* 추가 랭킹 카드들 */}
			{Array.from({ length: 4 }).map((_, idx) => (
				<Skeleton key={idx} className="w-full h-12 rounded" />
			))}
		</div>
	);
}
