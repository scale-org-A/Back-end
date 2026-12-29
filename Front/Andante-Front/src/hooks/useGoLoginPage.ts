import { useNavigate } from "react-router-dom";

export default function useGoLoginPage() {
	const navigate = useNavigate();

	const goLoginPage = () => {
		navigate("/auth/login");
	};

	return goLoginPage;
}
