import { useEffect, useState } from "react";
import { useLocation, useNavigate, useSearchParams } from "react-router-dom";
import { FaSun, FaMoon, FaRegUser } from "react-icons/fa6";
import { IoIosCloseCircleOutline } from "react-icons/io";
import { SearchIcon } from "lucide-react";
import { Link } from "react-router";
import clsx from "clsx";
import { useQueryClient } from "@tanstack/react-query";
import { useTheme } from "@/components/theme-provider";
import sysbol from "@/assets/images/symbol.png";
import { Button } from "@/components/ui/button";
import { Avatar, AvatarFallback, AvatarImage } from "@/components/ui/avatar";
import { logoutAPI } from "@/api/auth";
import { useToast } from "@/hooks/use-toast";
import { ToastAction } from "@/components/ui/toast";
import {
	DropdownMenu,
	DropdownMenuContent,
	DropdownMenuItem,
	DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu";
import useUserStore from "@/lib/store/userStore";
import useAuthStore from "@/lib/store/authStore";

export default function HeaderTop({
	shouldShowBottom,
	shouldShowBottomComment,
	shouldShowBottomChallenge,
}: {
	shouldShowBottom: boolean;
	shouldShowBottomComment: boolean;
	shouldShowBottomChallenge: boolean;
}) {
	const { theme, setTheme } = useTheme();
	const location = useLocation();
	const navigate = useNavigate();
	const { toast } = useToast();
	const [searchParams] = useSearchParams();
	const query = searchParams.get("keyword");
	const [searchValue, setSearchValue] = useState(query ?? "");
	const isSearchPage = location.pathname.includes("search");
	const { token, clearToken } = useAuthStore();
	const { user, clearUser } = useUserStore();
	const queryClient = useQueryClient();

	// 검색 실행 함수: 입력값을 q 파라미터로 추가하여 /search 페이지로 이동
	const handleSearch = () => {
		// 입력값이 있을 때만 이동 (빈 문자열이면 이동하지 않음)
		if (searchValue.trim() !== "") {
			navigate(`/search?keyword=${encodeURIComponent(searchValue)}`);
		} else {
			toast({
				variant: "destructive",
				title: "유효한 검색어를 입력해주세요.",
				description: "빈 공백은 입력하실 수 없습니다.",
				action: <ToastAction altText="다시 시도">다시 시도</ToastAction>,
			});
		}
	};

	const handleLogout = async () => {
		try {
			await logoutAPI();
			toast({
				title: "로그아웃 성공",
				description: "성공적으로 로그아웃 하였습니다.",
				variant: "success",
			});
			clearToken();
			clearUser();
			queryClient.removeQueries({ queryKey: ["getChallengeRecommend"] });
			queryClient.removeQueries({ queryKey: ["getMyChallenging"] });
			queryClient.removeQueries({ queryKey: ["getMyMainProfile"] });
			queryClient.removeQueries({ queryKey: ["availableBadges"] });
			navigate("/home");
		} catch (error) {
			toast({
				title: "로그아웃 실패",
				description: "로그아웃 도중 오류가 발생했습니다.",
				variant: "destructive",
			});
		}
	};

	// query가 변경될 때마다 빈 문자열("")로 업데이트 처리
	useEffect(() => {
		setSearchValue(query ?? "");
	}, [query]);

	return (
		<div
			className={clsx(
				"h-[56px] py-2 flex gap-6 px-5 justify-between",
				!shouldShowBottom &&
					shouldShowBottomComment &&
					shouldShowBottomChallenge &&
					"border-b border-b-[#E8E8E8] dark:border-b-gray-600",
			)}
		>
			<Link to="/home" className="cursor-pointer">
				<div className="flex">
					<img src={sysbol} alt="logo" className="h-10" />
					{!isSearchPage && (
						<p className="hidden 2xs:block font-medium text-2xl leading-10 ml-1 dark:text-gray-300">
							안단테
						</p>
					)}
				</div>
			</Link>
			{isSearchPage ? (
				<div className="flex items-center h-10 bg-gray-100 dark:bg-gray-700 rounded-full px-4 flex-1 min-w-0">
					<input
						type="text"
						placeholder="곡명, 작곡가를 검색해보세요"
						value={searchValue}
						onChange={(e) => setSearchValue(e.target.value)}
						onKeyDown={(e) => {
							if (e.key === "Enter") {
								handleSearch();
							}
						}}
						className="w-full bg-transparent outline-none placeholder-gray-400 text-base"
					/>
					{searchValue && (
						<IoIosCloseCircleOutline
							className="mr-2 cursor-pointer"
							onClick={() => setSearchValue("")}
							size={24}
						/>
					)}
					<SearchIcon
						onClick={handleSearch}
						className="text-black w-5 h-5 cursor-pointer dark:text-gray-100"
					/>
				</div>
			) : (
				<>
					<Link className="flex-1" to="/search">
						<div className="hidden xs:flex items-center h-10 bg-gray-100 dark:bg-gray-700 rounded-full px-4 min-w-0">
							<span className="w-full bg-transparent outline-none text-gray-400 text-base">
								곡명, 작곡가를 검색해보세요
							</span>
							<SearchIcon className="text-black w-5 h-5 cursor-pointer dark:text-gray-100" />
						</div>
					</Link>
					<div className="flex gap-5">
						<div className="flex xs:hidden items-center">
							<Link to="/search">
								<Button
									variant="ghost"
									className="p-2 rounded-full bg-white dark:bg-gray-800 hover:bg-gray-200 dark:hover:bg-gray-700 transition-colors"
								>
									<SearchIcon size={24} />
								</Button>
							</Link>
						</div>
						<div className="flex items-center">
							<Button
								variant="ghost"
								className="p-2 rounded-full bg-white dark:bg-gray-800 hover:bg-gray-200 dark:hover:bg-gray-700 transition-colors"
								onClick={() => setTheme(theme === "dark" ? "light" : "dark")}
							>
								{theme === "dark" ? <FaSun size={24} /> : <FaMoon size={24} />}
							</Button>
						</div>
						<div className="flex items-center">
							{token && user ? (
								<DropdownMenu>
									<DropdownMenuTrigger className="bg-white dark:bg-gray-800">
										<Avatar>
											<AvatarImage src={user.imgURL} />
											<AvatarFallback>{user.nickname}</AvatarFallback>
										</Avatar>
									</DropdownMenuTrigger>
									<DropdownMenuContent className="translate-x-[-24px]">
										<DropdownMenuItem className="justify-center" asChild>
											<Link to="/auth/mypage">
												<span>마이페이지</span>
											</Link>
										</DropdownMenuItem>
										<DropdownMenuItem
											className="justify-center"
											onClick={handleLogout}
										>
											<span>로그아웃</span>
										</DropdownMenuItem>
									</DropdownMenuContent>
								</DropdownMenu>
							) : (
								<Button
									asChild
									variant="ghost"
									className="p-2 rounded-full bg-white dark:bg-gray-800 hover:bg-gray-200 dark:hover:bg-gray-700 transition-colors"
								>
									<Link to="/auth/login">
										<FaRegUser className="cursor-pointer" size={24} />
									</Link>
								</Button>
							)}
						</div>
					</div>
				</>
			)}
		</div>
	);
}
