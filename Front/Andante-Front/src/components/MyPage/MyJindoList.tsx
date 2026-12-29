import { Link } from "react-router";
import { IoIosArrowForward } from "react-icons/io";
import MyJindo from "./MyJindo";
import { MyJindoListProps } from "@/types/MyPage";
import useUserStore from "@/lib/store/userStore.ts";

export default function MyJindoList({ jindoList, isOwner }: MyJindoListProps) {
	const {user} = useUserStore();

	return (
		<section className="flex flex-col p-5 shadow-custom dark:bg-gray-700 rounded-2xl">
			<section className="flex flex-row justify-between">
				<p className="dark:text-gray-400">월간 진도 카드</p>
				{!isOwner &&
					<Link to={`/jindo/${user?.id}`} className="bg-white dark:bg-gray-700">
						<IoIosArrowForward className="dark:fill-[#666666]" />
					</Link>
				}
			</section>
			<section className="grid grid-cols-10 gap-4 py-5">
				{jindoList.map((jindo) => (
					<MyJindo
						key={jindo.createdAt}
						createdAt={jindo.createdAt}
						count={jindo.count}
						level={jindo.count >= 5 ? 5 : jindo.count}
					/>
				))}
			</section>
		</section>
	);
}
