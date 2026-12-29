import { ReactNode, useEffect } from "react";
import { useNavigate } from "react-router";
import useAuthStore from "@/lib/store/authStore";
import useUserStore from "@/lib/store/userStore";

interface ProtectedPageProps {
	children: ReactNode;
}

export default function ProtectedPage({ children }: ProtectedPageProps) {
	const navigate = useNavigate();

	const { token } = useAuthStore();
	const { user } = useUserStore();

	useEffect(() => {
		if (!(token || user)) {
			navigate("/auth/login");
		}
	}, [token, user, navigate]);

	/* eslint-disable-next-line react/jsx-no-useless-fragment */
	return <>{children}</>;
}
