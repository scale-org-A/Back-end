import { useState } from "react";
import { IoMdSettings } from "react-icons/io";
import { Link } from "react-router";
import { MyProfileSectionProps } from "@/types/MyPage";
import MyInfo from "./MyInfo";
import MyProfileImg from "./MyProfileImg";
import ExpBar from "../Profile/ExpBar";
import MyJindoList from "./MyJindoList";
import MyBadgeList from "./MyBadgeList";
import MyTabButton from "./MyTabButton";

export default function MyProfileCard({
	userId,
	nickname,
	imgUrl,
	followees,
	followings,
	total_Likes,
	level,
	nowLevelExp,
	nowLevelMaxExp,
	streaksSummaryDTO,
	myBadgeDTO,
	onClick,
}: MyProfileSectionProps) {
	const [activeTab, setActiveTab] = useState("jindo");

	const handleTabClick = (tab: string) => {
		setActiveTab(tab);
	};

	return (
		<section className="flex flex-col gap-5 p-5">
			<section className="flex flex-row items-center gap-5">
				<MyProfileImg img={imgUrl} />

				<section className="flex flex-col flex-grow">
					<section className="flex flex-wrap justify-between ">
						<section className="flex flex-wrap gap-1 pb-3">
							<h2 className="text-2xl font-bold">{nickname}</h2>
							<button
								type="button"
								onClick={onClick}
								className="bg-white dark:bg-gray-800"
							>
								<IoMdSettings className="size-5 text-gray-400" />
							</button>
						</section>
						<section className="bg-[#1BD8F2] px-4 h-7 flex items-center justify-center rounded-2xl text-white mb-2 text-sm dark:bg-[#0288a6]">
							Level {level}
						</section>
					</section>
					<section className="flex items-center justify-center gap-6">
						<Link to="/auth/mypage/followers">
							<MyInfo content={followees} title="팔로워" />
						</Link>
						<Link to="/auth/mypage/followings">
							<MyInfo content={followings} title="팔로잉" />
						</Link>
						<MyInfo content={total_Likes} title="총 좋아요" />
					</section>
				</section>
			</section>

			<section className="flex flex-col justify-center items-center">
				<ExpBar
					nowLevelExp={nowLevelExp}
					nowLevelMaxExp={nowLevelMaxExp}
					myPage
				/>
			</section>

			<section className="flex items-center justify-center">
				<MyTabButton
					name="진도 카드"
					isActive={activeTab === "jindo"}
					onClick={() => handleTabClick("jindo")}
				/>
				<span className="mx-4 w-px h-6 bg-gray-300" />
				<MyTabButton
					name="뱃지"
					isActive={activeTab === "badge"}
					onClick={() => handleTabClick("badge")}
				/>
			</section>

			<section>
				{activeTab === "jindo"
					? streaksSummaryDTO && <MyJindoList jindoList={streaksSummaryDTO} />
					: myBadgeDTO && <MyBadgeList myBadges={myBadgeDTO} />}
			</section>
		</section>
	);
}
