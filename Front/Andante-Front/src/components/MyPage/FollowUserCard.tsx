import { Link } from "react-router";
import { useQueryClient } from "@tanstack/react-query";
import { Users } from "@/types/MyPage";
import { Button } from "../ui/button";
import useAuthStore from "@/lib/store/authStore";
import useUserUnFollow from "@/hooks/useUserUnFollow";
import { useToast } from "@/hooks/use-toast";
import useGoLoginPage from "@/hooks/useGoLoginPage";

interface FollowUserCardProps {
	user: Users;
	isFollowing: boolean;
}

export default function FollowUserCard({
	user,
	isFollowing,
}: FollowUserCardProps) {
	const { token } = useAuthStore();
	const { mutate: userUnFollow } = useUserUnFollow(user.id);
	const { toast } = useToast();
	const queryClient = useQueryClient();
	const goLoginPage = useGoLoginPage();

	/* eslint-disable @typescript-eslint/no-explicit-any */
	const handleUserUnFollow = (e: any) => {
		e.preventDefault();
		e.stopPropagation();
		if (token) {
			userUnFollow(undefined, {
				onSuccess: () => {
					queryClient.invalidateQueries({
						queryKey: ["getAllFollowings"],
					});
					toast({
						title: "팔로우 취소",
						description: "팔로우가 취소되었습니다.",
						variant: "destructive",
					});
				},
			});
		} else {
			toast({
				title: "팔로우 취소 실패",
				description: "로그인 후 이용해주시기 바랍니다.",
				variant: "destructive",
				action: (
					<Button variant="link" onClick={goLoginPage}>
						로그인
					</Button>
				),
			});
		}
	};

	return (
		<Link key={user.id} to={`/profile/${user.id}`}>
			<div className="flex py-2 h-20 ">
				<div className="flex items-center justify-center ">
					<img
						className="w-16 h-16 rounded-full"
						src={user.imgURL}
						alt={user.nickname}
					/>
				</div>
				<div className="flex flex-grow justify-between items-center ml-3">
					<span className="font-semibold">{user.nickname}</span>
					{isFollowing ? (
						<Button
							onClick={handleUserUnFollow}
							className="h-8 px-3 rounded-2xl bg-gray-200 text-gray-700 text-xs font-medium leading-5"
						>
							팔로잉 중
						</Button>
					) : (
						<Button className="h-8 px-3 rounded-2xl bg-gray-200 text-gray-700 text-xs font-medium leading-5">
							프로필 보기
						</Button>
					)}
				</div>
			</div>
		</Link>
	);
}
