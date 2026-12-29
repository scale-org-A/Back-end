import { Skeleton } from "@/components/ui/skeleton";

export default function MainProfileCardBadgeListSkeleton() {
	return (
		<div className="flex flex-col px-2.5 py-3.5">
			<div className="flex justify-between items-center">
				<Skeleton className="w-16 h-4 rounded-md" />
				<Skeleton className="w-24 h-4 rounded-md" />
			</div>
			<div className="flex items-center gap-2 mt-2">
				{Array.from({ length: 4 }).map((_, index) => (
					/* eslint-disable react/no-array-index-key */
					<Skeleton key={index} className="w-10 h-10 rounded-md" />
				))}
			</div>
		</div>
	);
}
