import { Skeleton } from "@/components/ui/skeleton";

export default function JindoRecordTableSkeleton() {
	return (
		<section className="px-5 mb-3">
			{/* 제목 */}
			<section className="flex justify-between py-2">
				<Skeleton className="w-32 h-6 rounded-md dark:bg-gray-500" />
			</section>

			<section className="px-4 py-4">
				{/* 헤더 */}
				<section className="flex flex-row pb-2 border-b mb-2 dark:text-gray-100 justify-between">
					<Skeleton className="w-16 h-5 rounded-md" />
					<Skeleton className="w-16 h-5 rounded-md" />
					<Skeleton className="w-16 h-5 rounded-md" />
				</section>

				{/* 내용물 */}
				<section className="flex flex-row justify-between pb-1 ">
					<Skeleton className="w-5 h-5 rounded-md" />
					<Skeleton className="w-40 h-5 rounded-md justify-center" />
					<Skeleton className="w-7 h-5 rounded-md" />
				</section>
				<section className="flex flex-row justify-between pb-1">
					<Skeleton className="w-5 h-5 rounded-md" />
					<Skeleton className="w-40 h-5 rounded-md" />
					<Skeleton className="w-7 h-5 rounded-md" />
				</section>
				<section className="flex flex-row justify-between pb-1">
					<Skeleton className="w-5 h-5 rounded-md" />
					<Skeleton className="w-40 h-5 rounded-md" />
					<Skeleton className="w-7 h-5 rounded-md" />
				</section>
				<section className="flex flex-row justify-between pb-1">
					<Skeleton className="w-5 h-5 rounded-md" />
					<Skeleton className="w-40 h-5 rounded-md" />
					<Skeleton className="w-7 h-5 rounded-md" />
				</section>
			</section>
		</section>
	);
}
