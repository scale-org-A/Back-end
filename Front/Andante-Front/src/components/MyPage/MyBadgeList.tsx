import { Link } from "react-router";
import { IoIosArrowForward } from "react-icons/io";
import { MyBadgeListProps } from "@/types/MyPage";
import {Tooltip, TooltipContent, TooltipProvider, TooltipTrigger} from "@/components/ui/tooltip.tsx";
import baseS3Url from "@/api/s3Uri-commons.ts";

export default function MyBadgeList({ myBadges, isOwner }: MyBadgeListProps) {
	const badgeS3Url=`${baseS3Url}/system/badge`;

	return (
		<section className="flex flex-col p-5 shadow-custom dark:bg-gray-700 rounded-2xl">
			<section className="flex flex-row justify-between">
				<p className="dark:text-gray-400">뱃지</p>
				{!isOwner &&
					<Link to="/badge" className="bg-white dark:bg-gray-700">
						<IoIosArrowForward className="dark:fill-[#666666]" />
					</Link>
				}
			</section>

			<section className="flex gap-5 flex-wrap items-center py-5">
				{myBadges.length > 0 ? (
					myBadges.map((badge) => (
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
									{!isOwner && <p>{badge.description}</p>}
								</TooltipContent>
							</Tooltip>
						</TooltipProvider>
					))
				) : (
					<span className="text-sm mx-auto">뱃지가 없습니다. {!isOwner && <span>도전하세요!</span>}</span>
				)}
			</section>
		</section>
	);
}
