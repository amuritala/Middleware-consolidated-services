# service-api
# Middleware-consolidated-services

## Browser access

Set `APP_CORS_ALLOWED_ORIGINS` to a comma-separated list of trusted browser
origins (including scheme and port where applicable), for example
`https://sandbox.skybanksl.com,http://10.1.12.20`. The default allows only
`http://localhost:5173` and `http://localhost:3000`. Deployments behind a
reverse proxy should include their public UI origin, even when the browser
uses the same host for the UI and API.

## Telephone updates

POST `/api/service/account-class/updateTelephone` accepts
`{"customer_no":"123","telephone":"5551234"}` and forwards the response
from OtherServices. It requires `ROLE_CLIENT` and `ROLE_UPDATE_PHONE_NUMBER`.
Configure the downstream base URL with `ACCOUNT_CLASS_SERVICE_URL`; the default
is `http://localhost:9089/`.

POST `/api/service/account-class/InsertMandate` forwards a customer signature
mandate (`cifId`, `branch`, `cifSigName`, `signatures`, `accounts`) to
OtherServices `/api/v1/accountclass/InsertMandate`. It requires `ROLE_CLIENT`
and `ROLE_INSERT_MANDATE`.

GET `/api/service/account-class/branches` returns the active branch list from
OtherServices `/api/v1/accountclass/branches`. It requires
`ROLE_VIEW_ACCOUNT_CLASS_DATA`.

## Manual account status changes

The authenticated POST endpoints `/api/service/createStatusChange`,
`/api/service/queryStatusChange`, and `/api/service/modifyStatusChange` proxy
the corresponding FCUBS Account Status Change service operations. They require
`ROLE_CLIENT` and `ROLE_CHANGE_ACCOUNT_STATUS`. The existing
`/api/service/account-status-change` endpoint is unchanged.

Set `MANUAL_ACCOUNT_STATUS_SERVICE_URL` to the source service's base URL;
it defaults to `http://localhost:9091/`. Run the source service separately on
that port (or configure both services consistently). `since` is an XML date or
date-time string and `seqno` is a decimal number. Create and modify accept
`custacno`, `branch`, `since`, `seqno`, `newstat`, `acstatndr1`, `acstatnocr`,
`acstatfrozen`, `acstatdepost`, `acstatchgauto`, `dormant`, `fromstatus`,
`nodr`, `acstatncr`, `acstatfrzn`, and `acstatdepst`; query accepts the first
four fields.

The source service currently ignores query `seqno` and create/modify
`acstatfrzn`, and labels the modify SOAP operation `QueryManStatChange`.
It also strips the time and timezone from `since` and expects it to be present.
These source-side behaviors are not changed by this proxy.

## Exchange rate

Authenticated POST `/api/service/exchangerate` proxies
`POST /api/v1/exchangerate` on the ExchangeRate service. It requires
`ROLE_CLIENT` and `ROLE_QUERY_EXCHANGE_RATE`. Request body fields:
`brncd`, `ccy1`, `ccy2`.

Set `EXCHANGE_RATE_SERVICE_URL` (default `http://localhost:9093/`).

## Corporate deposit

Authenticated POSTs:

- `/api/service/bookCorpDeposit` → `/api/v1/bookCorpDeposit` (`ROLE_BOOK_CORP_DEPOSIT`)
- `/api/service/queryCorpDeposit` → `/api/v1/queryCorpDeposit` (`ROLE_QUERY_CORP_DEPOSIT`)
- `/api/service/modifyCorpDeposit` → `/api/v1/modifyCorpDeposit` (`ROLE_MODIFY_CORP_DEPOSIT`)

Each also requires `ROLE_CLIENT`. Set `CORPORATE_DEPOSIT_SERVICE_URL`
(default `http://localhost:9092/`).

## Flex loan

Authenticated POSTs:

- `/api/service/bookloan` → `/api/v1/bookloan` (`ROLE_BOOK_LOAN`)
- `/api/service/queryLoan` → `/api/v1/queryLoan` (`ROLE_QUERY_LOAN`)
- `/api/service/modifyLoan` → `/api/v1/modifyLoan` (`ROLE_MODIFY_LOAN`)

Each also requires `ROLE_CLIENT`. Set `FLEX_LOAN_SERVICE_URL`
(default `http://localhost:9094/`). Run Flex-loan-service on **9094**
(not 9091) so it does not collide with manual account status.
