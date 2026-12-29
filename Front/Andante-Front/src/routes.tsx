import { createBrowserRouter } from "react-router-dom";
import MainLayout from "@/layouts/MainLayout";
import NotFound404 from "@/pages/commons/NotFound404";
import OnBoard from "@/pages/OnBoard";
import Home from "@/pages/Home";
import { Login, SignUp, KakaoCallback, NaverCallback } from "@/pages/auth";
import Ranking from "@/pages/ranking/Ranking";
import MyPage from "@/pages/user/MyPage";
import {
	FeedList,
	FeedDetail,
	FeedCommentList,
	FeedUpload,
} from "@/pages/feed";
import { Badges } from "@/pages/badge";
import {
	ChallengePage,
	ChallengeRecord,
	ChallengeDetail,
	ChallengeUpload,
} from "@/pages/challenge";
import JindoDetail from "./pages/Jindo/JindoDetail";
import Search from "@/pages/search/Search";
import ProtectedPage from "./components/commons/ProtectedPage";
import MyFollowings from "./pages/user/MyFollowings";
import MyFollowers from "./pages/user/MyFollowers";
import UserProfile from "./pages/user/UserProfile";

const router = createBrowserRouter([
	{
		path: "/",
		element: <OnBoard />,
		errorElement: <NotFound404 />,
	},
	{
		path: "/",
		element: <MainLayout />,
		errorElement: <NotFound404 />,
		children: [
			{
				path: "home",
				element: <Home />,
			},
			{
				path: "ranking",
				element: <Ranking />,
			},
			{
				path: "feed",
				children: [
					{
						path: "",
						element: <FeedList />,
					},
					{
						path: "upload",
						element: (
							<ProtectedPage>
								<FeedUpload />
							</ProtectedPage>
						),
					},
					{
						path: ":feedId",
						element: <FeedDetail />,
					},
					{
						path: ":feedId/comments",
						element: <FeedCommentList />,
					},
				],
			},
			{
				path: "challenge",
				children: [
					{
						path: "",
						element: <ChallengePage />,
					},
					{
						path: ":challengeId",
						element: <ChallengeDetail />,
					},
					{
						path: ":challengeId/upload",
						element: (
							<ProtectedPage>
								<ChallengeUpload />
							</ProtectedPage>
						),
					},
					{
						path: ":challengeId/records/:userpk",
						element: (
							// <ProtectedPage>
								<ChallengeRecord />
							// </ProtectedPage>
						),
					},
				],
			},
			{
				path: "auth",
				children: [
					{
						path: "login",
						element: <Login />,
					},
					{
						path: "signup",
						element: (
							<ProtectedPage>
								<SignUp />
							</ProtectedPage>
						),
					},
					{
						path: "mypage",
						element: (
							<ProtectedPage>
								<MyPage />
							</ProtectedPage>
						),
					},
					{
						path: "mypage/followings",
						element: (
							<ProtectedPage>
								<MyFollowings />
							</ProtectedPage>
						),
					},
					{
						path: "mypage/followers",
						element: (
							<ProtectedPage>
								<MyFollowers />
							</ProtectedPage>
						),
					},
					{
						path: "login/kakao",
						element: <KakaoCallback />,
					},
					{
						path: "login/naver",
						element: <NaverCallback />,
					},
				],
			},
			{
				path: "badge",
				children: [
					{
						path: "",
						element: (
							<ProtectedPage>
								<Badges />
							</ProtectedPage>
						),
					},
				],
			},
			{
				path: "jindo",
				children: [
					{
						path: ":id",
						element: (
							// <ProtectedPage>
								<JindoDetail />
							// </ProtectedPage>
						),
					},
				],
			},
			{
				path: "search",
				element: <Search />,
			},
			{
				path: "profile/:userId",
				element: <UserProfile />,
			},
		],
	},
]);

export default router;
