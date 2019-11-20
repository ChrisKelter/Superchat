import {User} from '../data/user/user';

export class Channel {
  id: number;
  name: string;
  users: User[];
  creator: User;
  isPublic: boolean;
  messages: Message[];
}

export class Message {
  id: number;
  text: string;
  timestamp: string;
  creator: User;
}



