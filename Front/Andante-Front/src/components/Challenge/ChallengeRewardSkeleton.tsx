import { Skeleton } from "@/components/ui/skeleton";

export default function ChallengeRewardsSkeleton() {
	return (
		<div className="w-full bg-[#F7F7FA] rounded-2xl p-5 dark:bg-gray-700">
			<Skeleton className="w-full h-6 mb-6" />
			<div className="flex flex-col gap-6">
				{/* 뱃지 영역 */}
				<div className="flex items-center gap-2 justify-between">
					<Skeleton className="w-16 h-6" />
					<div className="flex gap-2">
						{Array.from({ length: 3 }).map((_, idx) => (
							/* eslint-disable react/no-array-index-key */
							<Skeleton key={idx} className="w-10 h-10 rounded-full" />
						))}
					</div>
				</div>
				{/* 경험치 영역 */}
				<div className="flex items-center gap-2 justify-between">
					<Skeleton className="w-16 h-6" />
					<Skeleton className="w-20 h-6" />
				</div>
			</div>
		</div>
	);
}
