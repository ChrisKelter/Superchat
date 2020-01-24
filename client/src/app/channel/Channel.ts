import {User} from '../data/user/user';
import {Tag} from "../tags/Tag";

export class Channel {
  id: number;
  name: string;
  users: User[];
  moderators: User[];
  invited: User[];
  creator: User;
  isPublic: boolean;
  isBlocked: boolean;
  messages: string[];
  subChannels: Channel[];
}
export class Message {
  id: number;
  text: string;
  timestamp: string;
  creator: User;
  tags: Tag[];
  attachment: string;
}



