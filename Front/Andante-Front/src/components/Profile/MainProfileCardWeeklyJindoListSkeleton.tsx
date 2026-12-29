import { Skeleton } from "@/components/ui/skeleton";

export default function MainProfileCardWeeklyJindoListSkeleton() {
	return (
		<div className="flex flex-col px-2.5 py-3.5">
			<div className="flex justify-between items-center">
				<Skeleton className="w-32 h-4 rounded-md" />
				<Skeleton className="w-16 h-4 rounded-md" />
			</div>
			<div className="flex justify-center items-center gap-2 mt-2">
				{Array.from({ length: 14 }).map((_, index) => (
					/* eslint-disable react/no-array-index-key */
					<Skeleton key={index} className="w-8 h-8 rounded-full" />
				))}
			</div>
		</div>
	);
}
