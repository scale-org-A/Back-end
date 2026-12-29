import { Skeleton } from "@/components/ui/skeleton";

export default function RankingSkeleton() {
	return (
		<div className="flex flex-col gap-6 p-5">
			{/* 타이틀 스켈레톤 */}
			<Skeleton className="h-8 w-40 rounded" />

			{/* 내 랭킹 카드 스켈레톤 */}
			<div className="flex flex-col gap-3 rounded-lg bg-[#F7F7F7] dark:bg-gray-300 p-4">
				<div className="flex items-center gap-3">
					{/* 프로필 이미지 자리 */}
					<Skeleton className="h-12 w-12 rounded-full" />
					<div className="flex flex-col gap-2">
						{/* 닉네임 자리 */}
						<Skeleton className="h-4 w-24 rounded" />
						{/* 레벨 및 exp 자리 */}
						<Skeleton className="h-3 w-16 rounded" />
					</div>
				</div>
			</div>

			{/* 상위 3개 카드 스켈레톤 */}
			<div className="flex h-[300px] gap-2.5">
				<Skeleton className="flex-1 rounded" />
				<div className="flex flex-col gap-2.5 flex-1">
					<Skeleton className="flex-1 rounded" />
					<Skeleton className="flex-1 rounded" />
				</div>
			</div>

			{/* 랭킹 리스트 스켈레톤 */}
			<div className="flex flex-col gap-3">
				{Array.from({ length: 5 }).map((_, idx) => (
					// eslint-disable-next-line react/no-array-index-key
					<Skeleton key={idx} className="h-12 rounded" />
				))}
			</div>
		</div>
	);
}
