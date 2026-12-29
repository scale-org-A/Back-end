import { Link, useLocation } from "react-router-dom";

export default function HeaderBottom() {
	const location = useLocation();

	// 현재 경로에 따라 텍스트 스타일을 반환합니다.
	const getLinkStyle = (path: string) =>
		location.pathname === path
			? "text-base font-bold dark:text-gray-400"
			: "text-[15px] font-light dark:text-gray-500";

	return (
		<div className="h-[50px] border-b border-[#E8E8E8] dark:border-gray-600">
			<div className="flex h-full">
				{/* 홈 탭 */}
				<Link to="/home" className="flex-1 group">
					<div className="relative flex flex-col justify-center items-center h-full">
						<p className={`${getLinkStyle("/home")} text-center`}>홈</p>
						<div
							className={`absolute bottom-0 left-0 right-0 h-0.5 transition duration-300 ${
								location.pathname === "/home"
									? "bg-gray-900 dark:bg-gray-600"
									: "bg-transparent group-hover:bg-gray-900 dark:group-hover:bg-gray-600"
							}`}
						/>
					</div>
				</Link>

				{/* 챌린지 탭 */}
				<Link to="/challenge" className="flex-1 group">
					<div className="relative flex flex-col justify-center items-center h-full">
						<p className={`${getLinkStyle("/challenge")} text-center`}>
							챌린지
						</p>
						<div
							className={`absolute bottom-0 left-0 right-0 h-0.5 transition duration-300 ${
								location.pathname === "/challenge"
									? "bg-gray-900 dark:bg-gray-600"
									: "bg-transparent group-hover:bg-gray-900 dark:group-hover:bg-gray-600"
							}`}
						/>
					</div>
				</Link>

				{/* 피드 탭 */}
				<Link to="/feed" className="flex-1 group">
					<div className="relative flex flex-col justify-center items-center h-full">
						<p className={`${getLinkStyle("/feed")} text-center`}>피드</p>
						<div
							className={`absolute bottom-0 left-0 right-0 h-0.5 transition duration-300 ${
								location.pathname === "/feed"
									? "bg-gray-900 dark:bg-gray-600"
									: "bg-transparent group-hover:bg-gray-900 dark:group-hover:bg-gray-600"
							}`}
						/>
					</div>
				</Link>

				{/* 랭킹 탭 */}
				<Link to="/ranking" className="flex-1 group">
					<div className="relative flex flex-col justify-center items-center h-full">
						<p className={`${getLinkStyle("/ranking")} text-center`}>랭킹</p>
						<div
							className={`absolute bottom-0 left-0 right-0 h-0.5 transition duration-300 ${
								location.pathname === "/ranking"
									? "bg-gray-900 dark:bg-gray-600"
									: "bg-transparent group-hover:bg-gray-900 dark:group-hover:bg-gray-600"
							}`}
						/>
					</div>
				</Link>
			</div>
		</div>
	);
}
