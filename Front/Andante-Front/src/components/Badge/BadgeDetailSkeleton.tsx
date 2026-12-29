export default function BadgeDetailSkeleton() {
    return (
        <div className="flex flex-col items-center gap-8">
            <div className="text-center flex flex-col gap-3 items-center">
                {/* 뱃지 이미지 스켈레톤 */}
                <div className="w-24 h-24 bg-gray-200 dark:bg-gray-700 rounded-full animate-pulse"/>

                {/* 제목 스켈레톤 */}
                <div className="w-32 h-8 bg-gray-200 dark:bg-gray-700 rounded animate-pulse"/>

                {/* 설명 스켈레톤 */}
                <div className="w-48 h-6 bg-gray-200 dark:bg-gray-700 rounded animate-pulse"/>
            </div>

            {/* 획득일자 스켈레톤 */}
            <div className="w-24 h-4 bg-gray-200 dark:bg-gray-700 rounded animate-pulse"/>
        </div>
    );
}