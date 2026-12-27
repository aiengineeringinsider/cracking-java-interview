# From a Commit to Production

A very small service, and the files around it. Appendix E of the book explains them.

| File | What it is | How we checked it |
| --- | --- | --- |
| `k8s/catalog.yaml` | Three instances, probes, limits, and a stop without lost requests | K3s 1.35 in a container, with `Load.java` during an update |
| `prometheus/alerts.yml` | Two alerts | `promtool check rules`, and the tests in `alerts-test.yml` |
| `github/workflows/build.yml` | Tests, and an image for each commit on `main` | `actionlint`. It never ran on GitHub |

## Try the Update Yourself

You need Docker and `kubectl`. Any small cluster works, for example the one of Docker Desktop.

```bash
mvn package
docker build -t catalog:1 .
kubectl apply -f k8s/catalog.yaml
kubectl rollout status deployment/catalog
```

Kubernetes must find the image `catalog:1`. With kind, run `kind load docker-image catalog:1`. With K3s, use `docker save catalog:1 | k3s ctr images import -`.

Start `Load.java` in one terminal, inside of the cluster or with an address that goes through the service, and not with `kubectl port-forward`, because that selects only one pod:

```bash
java Load.java http://<address of the service>/books/1 60
```

Start an update in a second terminal:

```bash
kubectl set env deployment/catalog VERSION=2
```

Then remove the part `lifecycle` from the file, and repeat it.

## Test the Alerts

```bash
docker run --rm -v ./prometheus:/p -w /p --entrypoint promtool prom/prometheus test rules alerts-test.yml
```
