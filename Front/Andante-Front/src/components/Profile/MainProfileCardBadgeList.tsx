import { Link } from "react-router";
import { MainProfileCardBadgeListProps } from "@/types/Badge";
import baseS3Url from "@/api/s3Uri-commons.ts";
import {
	Tooltip,
	TooltipContent,
	TooltipProvider,
	TooltipTrigger,
} from "@/components/ui/tooltip.tsx";

export default function MainProfileCardBadgeList({
	badgeList,
}: MainProfileCardBadgeListProps) {
	const badgeS3Url = `${baseS3Url}/system/badge`;

    return (
        <div className="flex flex-col px-2.5 py-3.5">
            <div className="flex justify-between items-center">
                <p className="text-sm font-semibold dark:text-gray-400">내 뱃지</p>
                <Link
                    to="/badge"
                    className="text-xs font-semibold text-[#888888] dark:text-gray-500 cursor-pointer"
                >
                    뱃지 도감 보기
                </Link>
            </div>
            <div
                className={`flex items-center gap-2 mt-2 ${
                    badgeList.length === 0 && "justify-center"
                }`}
            >
                {badgeList.length > 0 ? (
                    badgeList.map((badge) => (
                        <TooltipProvider key={badge.badgeId} delayDuration={100}>
                            <Tooltip>
                                <TooltipTrigger asChild>
                                    <div className="w-10 h-10 flex items-center cursor-pointer hover:opacity-80 rounded-full">
                                        <img
                                            src={`${badgeS3Url}/${badge.badgeId}.jpg`}
                                            alt={`badge-${badge.title}`}
                                            className="rounded-full"
                                        />
                                    </div>
                                </TooltipTrigger>
                                <TooltipContent>
                                    <p>{badge.title}</p>
                                    <p>{badge.description}</p>
                                </TooltipContent>
                            </Tooltip>
                        </TooltipProvider>
                    ))
                ) : (
                    <span className="text-sm py-3">뱃지가 없습니다. 도전하세요!</span>
                )}
            </div>
        </div>
    );
}
