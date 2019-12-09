import {User} from '../user/user';

export class Message {
  id: number;
  text: string;
  timestamp: string;
  creator: User;
}
