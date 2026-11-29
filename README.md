# service-api
# Middleware-consolidated-services

## Telephone updates

POST `/api/service/account-class/updateTelephone` accepts
`{"customer_no":"123","telephone":"5551234"}` and forwards the response
from OtherServices. It requires `ROLE_CLIENT` and `ROLE_UPDATE_PHONE_NUMBER`.
Configure the downstream base URL with `ACCOUNT_CLASS_SERVICE_URL`; the default
is `http://localhost:9089/`.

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
