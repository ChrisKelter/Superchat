/**
 * Model describing User
 * @author Christopher Kelter
 * @version 1.1
 */
import {Department} from './department';

export class User {
  username: string;
  roles: UserRole[];
  firstName: string;
  lastName: string;
  enabled: boolean;
  password: string;
  avatar: string;
  department: Department;
  phone: string;
  office: string;
  email: string;
  emailProperty: EmailProperty;
}

export enum UserRole {
  ADMIN = 'ADMIN',
  CHANNEL_EDITOR = 'CHANNEL_EDITOR',
  USER = 'USER'
}

export enum EmailProperty {
  NEVER = 'NEVER',
  DAILY = 'DAILY',
  WEEKLY = 'WEEKLY',
  MONTHLY = 'MONTHLY'
}
