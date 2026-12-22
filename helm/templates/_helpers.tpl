{{- define "kartops.name" -}}
kartops
{{- end }}


{{- define "kartops.labels" -}}
app.kubernetes.io/name: {{include "kartops.name" .}}
app.kubernetes.io/managedBy: {{ .Release.Service }}
helm.sh/chart: {{ .Chart.Name}}-{{ .Chart.Version }}
{{- end }}


{{- define "kartops.productSelectorLabels" -}}
app: product-service
{{- end }}

{{- define "kartops.orderSelectorLabels" -}}
app: order-service
{{- end }}

