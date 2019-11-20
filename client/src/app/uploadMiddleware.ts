import { print } from 'graphql/language/printer';

function isUpload(request) {
  if (request.variables) {
    for (const key in request.variables) {
      if (request.variables[key] instanceof FileList || request.variables[key] instanceof File) {
        return true;
      }
    }
  }
  return false;
}

export default class UploadMiddleware {
  applyMiddleware(req, next) {

    if (!isUpload(req)) {
        return next(req);
    }

    const body = new FormData();
    const variables = {};

    for (const key in req.variables) {
      const v = req.variables[key];

      if (v instanceof FileList) {
        Array.from(v).forEach(f => body.append(key, f));
      } else if (v instanceof File) {
        body.append(key, v);
        console.log(v);
      } else {
        variables[key] = v;
      }
    }


    body.append('operationName', req.operationName);
    body.append('query', print(req.query));
    body.append('variables', JSON.stringify(variables));
    console.log(req);
    req.query = undefined;
    req.body = body;
    console.log(req);
    return next(req);
  }
}
