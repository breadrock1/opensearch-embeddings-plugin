# Embeddings OpenSearch Plugins

There is simple custom OpenSearch Embeddings plugin project inspired by lack of opportunity to compute embeddings using
external deployed embeddings model as service. Also there is my own attempt to write own OpenSearch plugin as researching.

!!! Also results of ingest pipelines data must be the same as official ML plugin -> tokens stores into "embeddings.knn". 

This plugin repository has been based by [opensearch-plugin-template-java](https://github.com/opensearch-project/opensearch-plugin-template-java).
Thanks guys!!!

## Instsalling 

Just run this gradle command:

```shell
./gradlew bundlePlugin
```

And just copy `./build/distributions/opensearch-embeddings.jar` into OpenSearch container into `/tmp` directory for example.
And install it using `opensearch-plugin` utility:

```shell
opensearch-plugin install file:///tmp/opensearch-embeddings.jar
```

## Workflow

Just create new ingest pipeline from console or using any client with following structure:

```shell
PUT /_ingest/pipeline/new-ingest-pipeline
{
  "description": "Pipeline of embeddings generation",
  "processors": [
    {
      "text_chunker": {
        "input_field": "content",
        "target_field": "chunked_text",
        "chunking_strategy": "FIXED_SIZE",
        "chunk_size": 768,
        "chunk_overlap": 100
      }
    },
    {
      "text_tokenizer": {
        "input_field": "chunked_text",
        "target_field": "embeddings",
        "api_url": "http://localhost:8074/embed",
        "api_key": "optional-value",
        "model": "model-name-if-model-api-required",
        "timeout_seconds": 300
      }
    }
  ]
}
```

And try create any document and check what's happened)

```shell
PUT /my-own-index
{
  "settings": {
    "index": {
      "knn": true,
      "knn.algo_param.ef_search": 100
    },
    "default_pipeline": "embeddings-ingest-pipeline"
  },
  "mappings": {
    "properties": {
      "content": {
        "type": "text"
      },
      "embeddings": {
        "type": "nested",
        "properties": {
          "knn": {
            "type": "knn_vector",
            "dimension": 768,
            "method": {
              "engine": "lucene",
              "space_type": "l2",
              "name": "hnsw",
              "parameters": {}
            }
          }
        }
      }
    }
  }
}

POST /my-own-index/_doc?pipeline=new-ingest-pipeline
{
  "content": "The quick brown fox jumps over the lazy dog"
}
POST /my-own-index/_doc?pipeline=new-ingest-pipeline
{
  "content": "Fast animals leap over sleeping canines"
}
POST /my-own-index/_doc?pipeline=new-ingest-pipeline
{
  "content": "Artificial intelligence is transforming industries"
}

POST /my-own-index/_search
{"query": {"match_all": {}}}
```

## License
This code is licensed under the Apache 2.0 License. See [LICENSE.txt](LICENSE.txt).

## Copyright
Copyright OpenSearch Contributors. See [NOTICE](NOTICE.txt) for details.
