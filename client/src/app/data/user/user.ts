/**
 * Model describing User
 * @author Christopher Kelter
 * @version 1.0
 */
export class User {
  username: string;
  roles: UserRole[];
  firstName: string;
  lastName: string;
  enabled: boolean;
  password: string;
  avatar: string;
}

export enum UserRole {
  ADMIN = 'ADMIN',
  CHANNEL_EDITOR = 'CHANNEL_EDITOR',
  USER = 'USER'
}
