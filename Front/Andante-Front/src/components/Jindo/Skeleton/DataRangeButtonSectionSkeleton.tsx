import { Skeleton } from "../../ui/skeleton";

export default function DataRangeButtonSectionSkeleton() {
	return (
		<section className="flex gap-6 mb-6">
			<Skeleton className="w-full h-8 rounded-3xl dark:bg-gray-500" />
			<Skeleton className="w-full h-8 rounded-3xl dark:bg-gray-500" />
			<Skeleton className="w-full h-8 rounded-3xl dark:bg-gray-500" />
			<Skeleton className="w-full h-8 rounded-3xl dark:bg-gray-500" />
			<Skeleton className="w-full h-8 rounded-3xl dark:bg-gray-500" />
		</section>
	);
}
