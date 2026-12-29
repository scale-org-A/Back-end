import {useQuery} from "@tanstack/react-query";
import {useState} from "react";
import {BadgeListAPIResponse} from "@/types/Badge.ts";
import {getBadgeListAPI} from "@/api/badge.ts";
import {BadgeCard, BadgeCardSkeleton} from "@/components/Badge/index.ts";
import {BadgeDetail} from "@/pages/badge";
import baseS3Url from "@/api/s3Uri-commons.ts";

export default function BadgeList() {
    const [selectedBadgeId, setSelectedBadgeId] = useState<string | null>(null);
    const [selectedIsGet, setSelectedIsGet] = useState<boolean>(false);

    const {
        data: badgeListData,
        isLoading: isBadgeListLoading,
        isError,
    } = useQuery<BadgeListAPIResponse>({
        queryKey: ["badges", "list"],
        queryFn: getBadgeListAPI,
        staleTime: 1000 * 60 * 5,
    });

    return (
        <>
            <div className="grid grid-cols-3 gap-4 sm:gap-6 md:gap-8 justify-items-center p-4 sm:p-6 md:p-10">
                {isBadgeListLoading
                    ? Array.from({length: 24}).map((_, index) => (
                        <BadgeCardSkeleton key={`skeleton-${index}`}/>
                    ))
                    : badgeListData?.badges.map((badge) => (
                        <div
                            key={badge.badgeId}
                            onClick={() => {
                                setSelectedBadgeId(String(badge.badgeId));
                                setSelectedIsGet(badge.isGet);
                            }}
                            className="w-[80px] h-[80px] sm:w-[100px] sm:h-[100px] md:w-[112px] md:h-[112px] cursor-pointer 
                            transition-all duration-300 ease-in-out transform hover:scale-110 hover:rotate-3 
                            hover:shadow-lg hover:-translate-y-1 rounded-[24px] bg-white overflow-hidden"
                        >
                            <BadgeCard
                                badgeId={badge.badgeId}
                                imgUrl={`${baseS3Url}/system/badge/${badge.badgeId}.jpg`}
                                isGet={badge.isGet}
                            />
                        </div>
                    ))}
            </div>

            {/* 모달 */}
            {selectedBadgeId && (
                <BadgeDetail
                    id={selectedBadgeId}
                    isGet={selectedIsGet}
                    onClose={() => setSelectedBadgeId(null)}
                />
            )}
        </>
    );
}
