package org.example.tara;

import org.apache.spark.api.java.function.MapFunction;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Encoders;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.streaming.StreamingQuery;
import org.apache.spark.sql.streaming.StreamingQueryException;

import java.util.concurrent.TimeoutException;

public class TaraSparkApp {

    public static void main(String[] args) throws StreamingQueryException, TimeoutException {

        // 1) Start Spark
        SparkSession spark = SparkSession.builder()
                .appName("TaraOnSpark")
                .master("local[2]")      // run locally with 2 threads
                .getOrCreate();

        // Reduce noise in logs
        spark.sparkContext().setLogLevel("WARN");

        // 2) Read lines of text from a socket (netcat)
        Dataset<Row> lines = spark.readStream()
                .format("socket")
                .option("host", "localhost")
                .option("port", 9999)
                .load();
        // 'lines' has one column called "value" (type: string)

        // 3) Convert each incoming line into a TaraMessage object
        Dataset<TaraMessage> messages = lines.map(
                (MapFunction<Row, TaraMessage>) row ->
                        TaraMessage.fromRawString(row.getString(0)),
                Encoders.bean(TaraMessage.class)
        );

        // 4) Select columns from TaraMessage to show nicely in console
        Dataset<Row> pretty = messages.select(
                messages.col("instanceId"),
                messages.col("type"),
                messages.col("payload")
        );

        // 5) Write the structured stream to the console
        StreamingQuery query = pretty.writeStream()
                .format("console")
                .outputMode("append")
                .start();

        System.out.println("TaraSparkApp: running. Send text to port 9999 to see TARA messages.");

        // Keep running until you stop the program (Ctrl + C)
        query.awaitTermination();
    }
}
