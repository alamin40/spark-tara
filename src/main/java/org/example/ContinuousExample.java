package org.example;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.streaming.StreamingQuery;
import org.apache.spark.sql.streaming.StreamingQueryException;
import org.apache.spark.sql.streaming.Trigger;

import java.util.concurrent.TimeoutException;

import static org.apache.spark.sql.functions.col;

public class ContinuousExample {

    public static void main(String[] args) throws StreamingQueryException, TimeoutException {
        // 1) Create SparkSession
        SparkSession spark = SparkSession.builder()
                .appName("ContinuousStructuredStreamingExample")
                .master("local[2]")  // run locally with 2 threads
                .getOrCreate();

        // 2) Read from a built-in "rate" source
        //    This generates rows continuously: (timestamp, value)
        Dataset<Row> rateStream = spark.readStream()
                .format("rate")
                .option("rowsPerSecond", 5)   // adjust if you like
                .load();

        // Simple transformation: multiply the value by 2
        Dataset<Row> processed = rateStream
                .withColumn("value_times_two", col("value").multiply(2));

        // 3) Write to console using Continuous Processing mode
        StreamingQuery query = processed.writeStream()
                .format("console")
                .outputMode("append")
                // Key difference vs micro-batch: Continuous trigger
                .trigger(Trigger.Continuous("1 second"))
                // Needed for Structured Streaming: checkpoint directory
                .start();

        // Keep the query running
        query.awaitTermination();
    }
}
