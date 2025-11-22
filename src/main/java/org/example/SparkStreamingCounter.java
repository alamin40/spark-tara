package org.example;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.streaming.StreamingQuery;
import org.apache.spark.sql.streaming.StreamingQueryException;
import org.apache.spark.sql.streaming.Trigger;

import static org.apache.spark.sql.functions.*;

public class SparkStreamingCounter {

    public static void main(String[] args) throws Exception {

        // 1) Start Spark
        SparkSession spark = SparkSession.builder()
                .appName("TwoNodeWordCountExample")
                .master("local[2]")   // run locally with 2 threads
                .getOrCreate();


        // 2) Read from the socket where ProducerNode sends data
        Dataset<Row> lines = spark.readStream()
                .format("socket")
                .option("host", "localhost")
                .option("port", 9999)
                .load();
        // lines: a stream of rows with one column: "value" (string)

        // 3) Split each line into words
        Dataset<Row> words = lines.select(
                explode(split(col("value"), " ")).alias("word")
        );

        // 4) Count how many times each word appears
        Dataset<Row> wordCounts = words.groupBy("word").count();

        // 5) Write the counts to the console every few seconds (micro-batch)
        StreamingQuery query = wordCounts.writeStream()
                .outputMode("complete")        // print full counts every batch
                .format("console")             // show in terminal
                .trigger(Trigger.ProcessingTime("5 seconds"))
                .start();

        System.out.println("SparkStreamingCounter: started. Waiting for data from Producer...");

        // 6) Keep the stream running until you stop the program (Ctrl + C)
        query.awaitTermination();
    }
}
