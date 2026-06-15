# SWEN90007_2025_Part1A

<img width="220" height="495" alt="image" src="https://github.com/user-attachments/assets/c977de8d-6d25-4f83-b3d9-974ec3065048" />


Team Memember: Oliver Smith & Ziyi Qi & Nianran Pan


Student ID: 1171077 & 1334592 & 1445506


Unimelb Username: & Zqi2 & NIANRANP


Github Username: & ziyiqi & NIANRANP


Email: smithoj@student.unimelb.edu.au & zqi2@student.unimelb.edu.au  & NIANRANP@student.unimelb.edu.au


## 1. User & Role entities

Type: IS-A relationship\
Benefit: Code reuse and polymorphic behavior\
Implementation: Rider and Driver inherit common user properties (name, email, password)\
Assumptions:
- The implementation will enforce mandatory constraints on the user attributes & the uniqueness constraint on email.

## 2. Wallet

Type: Strong ownership (composition)\
Cardinality: One-to-one mandatory\
Lifecycle: Wallet cannot exist without user\
Business Rule: Every user must have exactly one wallet\
Assumptions:
- Using the ride->user->wallet associations the implementation should be able to transfer the funds for a given ride to and from the correct user accounts.
- The implementation will allow only the user to add to their balance.

## 3. Scheduling

Type: Weak ownership (aggregation)\
Cardinality: One-to-zero-or-one\
Flexibility: Multiple time blocks support complex scheduling patterns\
Business Rule: Drivers can operate with or without defined schedules\
Assumptions:
- If 1 or more timeblock entities are associated with the driver, then if a point in time is not in one of the time blocks then the driver is not available at that time otherwise they are available.
- If no timeblocks are associated with the driver then they are available at all times.

## 4. Ride Request Flow

Cardinality: One rider can request multiple rides\
Direction: Rider initiates the relationship\
Business Logic: Supports historical ride tracking and multiple concurrent requests\
Data Integrity: Each ride has exactly one requester
Bidirectional association as ride knows rider identity for drivers history, and rider knows ride so they can perform actions like request or cancel.
Assumptions:
- Since Ride has associations with the user roles and payment, and the user has access to ride, then for any given user the ride history  implementation will be able to get the details of Ride and if applicable the name of the other party in the transaction and payment.

## 5. Ride Acceptance Flow

Cardinality: Zero or one driver per ride, multiple rides per driver\
Business Rule: Rides may remain unaccepted(pending state)\
Constraint: Each ride can only be accepted by one driver\
Bidirectional association as Ride should know the identity of the driver for the riders history.

## 6. Payment Generation

Cardinality: One ride may generate zero or one payment\
Business Rule: Only completed rides generate payments\
Exception Handling: Cancelled rides do not produce payments\
Bidirectional association as payment needs a ride reference and ride originates from Ride. 



