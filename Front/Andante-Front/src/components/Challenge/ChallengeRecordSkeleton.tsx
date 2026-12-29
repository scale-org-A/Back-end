import { Skeleton } from "../ui/skeleton";

export default function ChallengeRecordSkeleton() {
	return (
		<>
			<section className="p-5">
				{/* 곡명 제목 */}
				<Skeleton className="w-full h-8 mb-2 rounded-md dark:bg-gray-500" />

				{/* 성장 곡선 제목 */}
				<Skeleton className="w-32 h-6 mb-1 rounded-md dark:bg-gray-500" />

				{/* 응원 메시지 */}
				<Skeleton className="w-64 h-5 rounded-md dark:bg-gray-500" />
			</section>
			<section className="px-5 my-6">
				{/* 차트 제목 */}
				<Skeleton className="w-40 h-6 mb-4 rounded-md dark:bg-gray-500" />

				{/* 차트 영역 */}
				<Skeleton className="w-full h-64 rounded-md dark:bg-gray-500" />
			</section>

			<section className="px-5 mb-3">
				{/* 제목 */}
				<Skeleton className="w-32 h-6 mb-4 rounded-md dark:bg-gray-500" />

				{/* 테이블 헤더 */}
				<section className="px-4 py-4">
					<section className="flex flex-row pb-2 border-b mb-2 dark:text-gray-100 justify-between">
						<Skeleton className="w-10 h-6 rounded-md dark:bg-gray-500" />
						<Skeleton className="w-10 h-6 rounded-md dark:bg-gray-500" />
						<Skeleton className="w-10 h-6 rounded-md dark:bg-gray-500" />
					</section>

					{/* 데이터 로딩 중 */}

					<section className="flex flex-row justify-between pb-1 dark:text-[#888888]">
						<Skeleton className="w-20 h-6 rounded-md dark:bg-gray-500" />
						<Skeleton className="w-40 h-6 rounded-md dark:bg-gray-500" />
						<Skeleton className="w-20 h-6 rounded-md dark:bg-gray-500" />
					</section>
					<section className="flex flex-row justify-between pb-1 dark:text-[#888888]">
						<Skeleton className="w-20 h-6 rounded-md dark:bg-gray-500" />
						<Skeleton className="w-40 h-6 rounded-md dark:bg-gray-500" />
						<Skeleton className="w-20 h-6 rounded-md dark:bg-gray-500" />
					</section>
					<section className="flex flex-row justify-between pb-1 dark:text-[#888888]">
						<Skeleton className="w-20 h-6 rounded-md dark:bg-gray-500" />
						<Skeleton className="w-40 h-6 rounded-md dark:bg-gray-500" />
						<Skeleton className="w-20 h-6 rounded-md dark:bg-gray-500" />
					</section>
					<section className="flex flex-row justify-between pb-1 dark:text-[#888888]">
						<Skeleton className="w-20 h-6 rounded-md dark:bg-gray-500" />
						<Skeleton className="w-40 h-6 rounded-md dark:bg-gray-500" />
						<Skeleton className="w-20 h-6 rounded-md dark:bg-gray-500" />
					</section>
					<section className="flex flex-row justify-between pb-1 dark:text-[#888888]">
						<Skeleton className="w-20 h-6 rounded-md dark:bg-gray-500" />
						<Skeleton className="w-40 h-6 rounded-md dark:bg-gray-500" />
						<Skeleton className="w-20 h-6 rounded-md dark:bg-gray-500" />
					</section>
				</section>
			</section>
		</>
	);
}
