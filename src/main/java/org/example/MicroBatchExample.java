package org.example;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.streaming.StreamingQuery;
import org.apache.spark.sql.streaming.StreamingQueryException;
import org.apache.spark.sql.streaming.Trigger;

import java.util.concurrent.TimeoutException;

import static org.apache.spark.sql.functions.*;

public class MicroBatchExample {

    public static void main(String[] args) throws StreamingQueryException, TimeoutException {
        SparkSession spark = SparkSession.builder()
                .appName("MicroBatchStructuredStreamingExample")
                .master("local[2]")
                .getOrCreate();

        // 1) Read from a socket stream (localhost:9999)
        Dataset<Row> lines = spark.readStream()
                .format("socket")
                .option("host", "localhost")
                .option("port", 9999)
                .load();

        // lines schema: value (string)
        Dataset<Row> words = lines.select(
                explode(split(col("value"), " ")).alias("word")
        );

        Dataset<Row> wordCounts = words.groupBy("word").count();

        // 2) Write to the console in "complete" mode using micro-batches
        StreamingQuery query = wordCounts.writeStream()
                .outputMode("complete")  // output full counts every batch
                .format("console")
                // micro-batch trigger every 5 seconds
                .trigger(Trigger.ProcessingTime("5 seconds"))
                // removed .option("truncate","false") to avoid method mismatch
                .start();

        query.awaitTermination();
    }
}
