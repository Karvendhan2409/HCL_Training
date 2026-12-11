# Day 22 - Bank Transfers and Concurrency

This exercise creates a `bank_transfer_lab` database and demonstrates:

- A committed money transfer
- A forced transfer failure followed by an explicit rollback
- A lost update with two concurrent MySQL sessions
- The same concurrency scenario fixed by `SELECT ... FOR UPDATE`

## 1. Create the database and test transfers

Run:

```sql
SOURCE path/to/bank_transfer.sql;
```

The script starts with 1,000 in account 1 and 500 in account 2. It commits a
200 transfer, then forces a 5,000 transfer to fail. The second transfer must
leave both balances unchanged and add no transfer-log row.

## 2. Demonstrate a lost update

Open two MySQL clients and use the same user and database.

Run this in session A:

```sql
SOURCE path/to/lost_update_session_a.sql;
```

Immediately run this in session B:

```sql
SOURCE path/to/lost_update_session_b.sql;
```

Both sessions read 1,000. Session B commits 800, then session A commits its stale
value of 900. The final balance is 900, so session B's update is lost.

## 3. Fix the lost update with a row lock

Run this in session A:

```sql
SOURCE path/to/locking_session_a.sql;
```

Immediately run this in session B:

```sql
SOURCE path/to/locking_session_b.sql;
```

Session A locks the row with `SELECT ... FOR UPDATE`. Session B waits, reads the
updated balance after the lock is released, and subtracts 200 from that current
value. The final balance is 700, preserving both updates.
