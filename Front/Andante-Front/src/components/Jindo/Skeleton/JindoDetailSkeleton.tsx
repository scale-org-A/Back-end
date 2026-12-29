import { Skeleton } from "@/components/ui/skeleton";
import DataRangeButtonSectionSkeleton from "./DataRangeButtonSectionSkeleton";
import DateRangeCalendarSkeleton from "./DateRangeSectionSkeleton";
import JindoRecordTableSkeleton from "./JindoRecordTableSkeleton";

export default function JindoDetailSkeleton() {
	return (
		<>
			<Skeleton className="w-20 h-5 mb-6" />
			<DataRangeButtonSectionSkeleton />
			<DateRangeCalendarSkeleton />
			<section className="flex flex-col mb-5">
				<Skeleton className="w-60 h-6 mb-6 mt-10 rounded-md dark:bg-gray-500" />
				<Skeleton className="w-full h-32 rounded-3xl dark:bg-gray-500" />
			</section>
			<JindoRecordTableSkeleton />
		</>
	);
}
