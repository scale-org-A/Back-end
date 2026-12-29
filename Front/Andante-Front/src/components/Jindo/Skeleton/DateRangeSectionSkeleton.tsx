import { Skeleton } from "../../ui/skeleton";

export default function DateRangeCalendarSkeleton() {
	return (
		<section className="mt-10 flex items-center justify-between">
			<Skeleton className="w-56 h-10 rounded-md dark:bg-gray-500" />
			<Skeleton className="px-4 py-2 rounded-xl w-10 h-5" />
			<Skeleton className="w-56 h-10 rounded-md dark:bg-gray-500" />
		</section>
	);
}
