import { create } from "zustand";
import { persist } from "zustand/middleware";

export interface UserProfile {
	id: number;
	imgURL?: string;
	nickname?: string;
}

interface UserState {
	user: UserProfile | null;
	setUser: (user: UserProfile) => void;
	clearUser: () => void;
}

const useUserStore = create<UserState>()(
	persist(
		(set) => ({
			user: null,
			setUser: (user: UserProfile) => set({ user }),
			clearUser: () => set({ user: null }),
		}),
		{
			name: "user-storage",
		},
	),
);

export default useUserStore;
