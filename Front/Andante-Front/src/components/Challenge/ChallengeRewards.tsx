import { IoDiamond } from "react-icons/io5";
import { ChallengeRewardsProps } from "@/types/Challenge.ts";
import useAvailableBadges from "@/hooks/useAvailableBadges";
import baseS3Url from "@/api/s3Uri-commons";
import useAuthStore from "@/lib/store/authStore";
import {
	Tooltip,
	TooltipContent,
	TooltipProvider,
	TooltipTrigger,
} from "@/components/ui/tooltip";

export default function ChallengeRewards({
	challengeId,
	exp,
}: ChallengeRewardsProps) {
	const { token } = useAuthStore();
	const { data: availableBadges, isLoading } = useAvailableBadges(challengeId);

	if (isLoading) {
		return (
			<div className="w-full bg-[#F7F7FA] rounded-2xl p-5 dark:text-gray-200 dark:bg-gray-700">
				<p className="mb-6 text-center text-[20px] font-bold d dark:text-gray-200">
					<span className="text-[#14B8CF]">이 챌린지</span>
					에서 획득할 수 있어요
				</p>

				<div className="flex flex-col gap-6 justify-center font-bold dark:text-gray-200">
					{/* 뱃지 */}
					<div className="flex items-center gap-2 justify-between">
						<span>뱃지</span>
						<div className="flex gap-2">
							{!token ? (
								<span className="text-sm text-gray-500 font-normal">
									로그인 후 획득 가능한 뱃지를 확인해보세요!
								</span>
							) : (
								<div className="animate-pulse w-10 h-10 bg-gray-200 rounded-full" />
							)}
						</div>
					</div>

					{/* 경험치 */}
					<div className="flex items-center gap-2 justify-between">
						<span>경험치</span>
						<div className="flex items-center gap-1.5 darK:bg-gray-200">
							<IoDiamond className="text-[#14B8CF]" />
							<span className="font-bold">
								{exp.toLocaleString()} exp
							</span>
						</div>
					</div>
				</div>
			</div>
		);
	}

	const totalExp = availableBadges?.reduce((sum, badge) => sum + Number(badge.exp || 0), 0) || 0;
	const finalExp = Number(totalExp) + Number(exp);

	return (
		<div className="w-full bg-[#F7F7FA] rounded-2xl p-5 dark:text-gray-200 dark:bg-gray-700">
			<p className="mb-6 text-center text-[20px] font-bold d dark:text-gray-200">
				<span className="text-[#14B8CF]">이 챌린지</span>
				에서 획득할 수 있어요
			</p>

			<div className="flex flex-col gap-6 justify-center font-bold dark:text-gray-200">
				{/* 뱃지 */}
				<div className="flex items-center gap-2 justify-between">
					<span>뱃지</span>
					<div className="flex flex-wrap justify-end gap-2">
						{/* eslint-disable no-nested-ternary */}
						{!token ? (
							<span className="text-sm text-gray-500 font-normal">
								로그인 후 획득 가능한 뱃지를 확인해보세요!
							</span>
						) : availableBadges && availableBadges.length > 0 ? (
							availableBadges.map((badge) => (
								<TooltipProvider key={badge.badgeId} delayDuration={100}>
									<Tooltip>
										<TooltipTrigger asChild>
											<img
												src={`${baseS3Url}/system/badge/${badge.badgeId}.jpg`}
												alt={badge.title}
												className="w-10 h-10 rounded-full cursor-pointer hover:opacity-80"
											/>
										</TooltipTrigger>
										<TooltipContent>
											<p>{badge.title}</p>
										</TooltipContent>
									</Tooltip>
								</TooltipProvider>
							))
						) : (
							<span className="text-sm text-gray-500 font-normal">
								모든 챌린지 뱃지를 획득하셨습니다!
							</span>
						)}
					</div>
				</div>

				{/* 경험치 */}
				<div className="flex items-center gap-2 justify-between">
					<span>경험치</span>
					<div className="flex items-center gap-1.5 darK:bg-gray-200">
						<IoDiamond className="text-[#14B8CF]" />
						<span className="font-bold">
							{finalExp.toLocaleString()} exp
						</span>
					</div>
				</div>
			</div>
		</div>
	);
}
