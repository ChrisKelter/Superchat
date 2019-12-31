import {User} from '../user/user';
import {Tag} from "../../tags/Tag";

export class Message {
  id: number;
  text: string;
  timestamp: string;
  creator: User;
  tags: Tag[];
}
