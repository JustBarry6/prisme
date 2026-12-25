import { Role } from '@shared/models/role';

export interface NavigationItem {
  label: string;
  icon: string;
  path: string;
  roles: readonly Role[];
}

/** Main navigation; each entry is only shown to the roles that may open it. */
export const NAVIGATION_ITEMS: readonly NavigationItem[] = [
  { label: 'Sinistres', icon: 'list_alt', path: '/claims', roles: ['HANDLER'] },
  { label: 'Mes sinistres', icon: 'folder_shared', path: '/my-claims', roles: ['CUSTOMER'] },
  { label: 'Déclarer un sinistre', icon: 'add_circle', path: '/claims/new', roles: ['CUSTOMER'] },
  { label: 'Tableau de bord', icon: 'monitoring', path: '/dashboard', roles: ['HANDLER', 'ADMIN'] },
  { label: 'Utilisateurs', icon: 'group', path: '/admin/users', roles: ['ADMIN'] },
];
