export class User {
  username: string;
  roles: UserRole[];
  firstName: string;
  lastName: string;
  enabled: boolean;
  password: string;
}

export enum UserRole {
  ADMIN,
  TEACHER,
  STUDENT
}
