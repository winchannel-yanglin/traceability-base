/**
  订单收货交易表（trans_id与do单一一对应）
 */
CREATE TABLE order_receipt_trans
(
    trans_id  bigint NOT NULL,
    gy_do_number varchar(60) NOT NULL,
    created_time datetime NULL
    PRIMARY KEY(trans_id)
)