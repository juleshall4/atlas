// The apps the site has guides for, in the order they show in the header.
export interface App {
	/** The first part of the app's guide addresses, such as "atlas" for /atlas/. */
	id: string;
	name: string;
	github: string;
}

export const apps: App[] = [
	{ id: 'atlas', name: 'Atlas', github: 'https://github.com/juleshall4/atlas' },
	{ id: 'maia', name: 'Maia', github: 'https://github.com/juleshall4/maia' },
];

export const sponsor = 'https://buymeacoffee.com/juleshall';

/** The app whose guide a page belongs to, from its address. */
export const appFor = (pathname: string) => apps.find((app) => pathname.startsWith(`/${app.id}/`) || pathname === `/${app.id}`);
