import { Skeleton } from "@/components/ui/skeleton";

export default function ChallengeHeaderSkeleton() {
	return (
		<div className="flex flex-col gap-6 overflow-x-hidden -mx-5">
			{/* 작곡가 이미지 영역 */}
			<Skeleton className="w-full h-[200px] rounded" />
			<div className="flex flex-col gap-2 px-5">
				{/* 노래 제목 */}
				<Skeleton className="w-3/4 h-8" />
				{/* 작곡가명 */}
				<Skeleton className="w-1/4 h-6" />
				{/* 태그들 */}
				<div className="flex gap-2">
					{Array.from({ length: 4 }).map((_, idx) => (
						/* eslint-disable react/no-array-index-key */
						<Skeleton key={idx} className="w-16 h-5 rounded" />
					))}
				</div>
				{/* 곡 길이 */}
				<Skeleton className="w-1/2 h-6" />
			</div>
		</div>
	);
}
