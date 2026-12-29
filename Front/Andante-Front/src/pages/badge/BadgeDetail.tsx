import {IoIosClose} from "react-icons/io";
import {useQuery} from "@tanstack/react-query";
import BadgeCard from "@/components/Badge/BadgeCard.tsx";
import {BadgeDetailAPIResponse, BadgeDetailProps} from "@/types/Badge.ts";
import {getBadgeDetail} from "@/api/badge.ts";
import {BadgeDetailSkeleton} from "@/components/Badge";
import baseS3Url from "@/api/s3Uri-commons.ts";

export default function BadgeDetail({id, onClose, isGet}: BadgeDetailProps) {
    const {
        data: badgeDetailData,
        isLoading: isBadgeDetailLoading,
        isError,
    } = useQuery<BadgeDetailAPIResponse>({
        queryKey: ["badge", "detail", id],
        queryFn: () => getBadgeDetail(id),
        staleTime: 1000 * 30 * 2,
    });

    return (
        <div
            className="fixed inset-0 bg-black/50 flex items-center justify-center z-50"
            onClick={(e) => {
                if (e.target === e.currentTarget) onClose();
            }}
        >
            <div className="bg-white dark:bg-gray-800 shadow-lg w-[90%] max-w-[400px] rounded-2xl relative p-8 animate-in fade-in zoom-in duration-200">
                <button
                    className="absolute top-4 right-4 p-2 hover:bg-gray-100 dark:hover:bg-gray-700 rounded-full transition-colors"
                    onClick={onClose}
                >
                    <IoIosClose className="size-6 text-gray-500" />
                </button>

                {isBadgeDetailLoading ? (
                    <BadgeDetailSkeleton />
                ) : isError ? (
                    <div className="text-center text-red-500 py-8">
                        뱃지 정보를 불러오는데 실패했습니다.
                    </div>
                ) : (
                    <div className="flex flex-col items-center gap-8 pt-4">
                        <div className="w-[180px] h-[180px] relative">
                            <BadgeCard
                                badgeId={badgeDetailData?.badgeId}
                                imgUrl={`${baseS3Url}/system/badge/${id}.jpg`}
                                isGet={isGet}
                            />
                        </div>

                        <div className="text-center space-y-4 w-full">
                            {isGet ? (
                                <>
                                    <h2 className="font-bold text-2xl dark:text-white">
                                        {badgeDetailData?.title}
                                    </h2>
                                    <p className="text-gray-600 dark:text-gray-300 text-base leading-relaxed">
                                        {badgeDetailData?.description}
                                    </p>
                                    {badgeDetailData?.createdAt && (
                                        <p className="text-gray-400 text-sm mt-4">
                                            획득일: {new Date(badgeDetailData.createdAt).toLocaleDateString()}
                                        </p>
                                    )}
                                </>
                            ) : (
                                <p className="text-gray-600 dark:text-gray-300 text-base leading-relaxed">
                                    아직 획득하지 못한 뱃지입니다.
                                </p>
                            )}
                        </div>
                    </div>
                )}
            </div>
        </div>
    );
}