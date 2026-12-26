# 0.1.0-rc.1 · Private handoff and conditional publication

Use the [execution record](../07-ship/PROMPT52_8_EXECUTION.md) and [installation steps](../../deploy/README.md). The protected offline package carries the original CI32 ZIP and an operator source snapshot. Verify the outer sidecar against an independently communicated owner checksum. Extract under a new 0700 directory and verify SHA256SUMS there. Change to operator/ and set release_zip in the installation instructions to the absolute sibling security-cleared-release-images.zip path. Use a clean isolated Docker daemon. A browser must trust only the synthetic certificate for this rehearsal.

IPAM example from the isolated run, conditional on independent checks of Docker allocations, VPN and host routes. Append this file with -f before up in dc. Use the same overlay on subsequent lifecycle commands.

```yaml
networks:
  database:
    ipam:
      config:
        - subnet: 10.207.8.0/28
  ingress:
    ipam:
      config:
        - subnet: 10.207.8.16/28
```

Keep two independently verified protected copies outside Git before CI expires. Record the operator revision separately from the CI source. Preserve the ZIP verbatim. After separate owner authorization, select the reviewed operator commit, create a signed annotated version tag and a draft GitHub prerelease with source attribution, manifest, installation, synthetic walkthrough, test results, limitations and independent checksums. Review access and verify a clean download before owner publication. Never upload local configuration, logs, raw ledgers, accounts, TLS material or dumps. A changed candidate needs a new version and its own gates.

Repository MIT terms cover project code. Retain copyright and license. Before binary transfer review Oracle registry terms for the precise derived server, Oracle Linux components, MySQL GPLv2 corresponding source obligations or commercial terms, Nginx binary notices, Ubuntu and Alpine packages, Temurin and bundled Java dependencies. Inventory exact versions and provenance, collect required notices and corresponding source including build scripts, check trademark and competition distribution rights. The removed mysql-shell may remain in lower layers. Hold third-party asset publication until owner clearance. Use an owner-operated private demonstration while rights remain open. References include [MySQL licensing](https://www.mysql.com/about/legal/licensing/oem/) and [Nginx license](https://nginx.org/LICENSE).

The [GCE plan](../../docs/design/GOOGLE_CLOUD_DEPLOYMENT_PLAN.md) retains private rehearsal and owner-only activation gates. Prompt 52.8 used Docker locally. Cloud verification awaits authorization and billing.

## Prompt 52.9 · Binary redistribution hold and contest path

The [clean-directory verification](../07-ship/PROMPT52_8_EXECUTION.md) supersedes the prior Docker availability limitation. Preserve the frozen ZIP under the reviewed private location and verify its hash on a second protected medium. Use [source setup](../../deploy/README.md#source-only-evaluator-fallback) or an owner-operated synthetic demonstration while clearance is pending. New operator instructions take precedence over historical comments inside the frozen ZIP. Review and approve the actual submission form, reviewer access, deadline and retention window. GitHub Actions expiry makes an owner-controlled retained copy essential.

### RC1 release inventory

These are compliance preparation steps. Owner or qualified reviewer must check applicability to the planned transfer, including private evaluator transfer. Keep binary distribution on hold until cleared. All three archives contain base layers. For layer provenance use the [workflow identities](../07-ship/PROMPT52_7_CI32_RELEASE_MANIFEST.json), [application Dockerfile](../../Dockerfile), [MySQL recipe](../../deploy/images/mysql/Dockerfile), [package assertions](../../deploy/images/mysql/expected-packages.txt) and [Nginx recipe](../../deploy/images/nginx/Dockerfile) at the selected source. Build recipes alone cannot reconstruct historical repository inputs.

| Component | Verified evidence and obligations | Outstanding distribution work |
| --- | --- | --- |
| QueueNexus | [MIT text](../../LICENSE) requires preserving copyright and permission notice in copies or substantial portions. | Retain original license including owner attribution. Check separately bundled static assets, fonts, documentation and research PDF permissions. |
| Oracle Community Server 8.4.13.1 and historical Shell | [Oracle registry instructions](https://docs.oracle.com/en/operating-systems/oracle-linux/docker/docker-UsingDockerRegistries.html) describe access terms. [MySQL dual licensing](https://www.mysql.com/about/legal/licensing/oem/) requires distribution-path review. MySQL archive layer index 2 (zero-based) includes usr/share/doc/mysql-shell/LICENSE despite later removal. | Verify accepted terms for that exact repository and downstream derived transfer. Inventory removed shell payload and bundled third-party code as well as active files. For applicable [GPLv2 section 3](https://opensource.org/license/GPL-2.0) provide complete matching machine-readable corresponding source, patches and build/install scripts or another valid route such as a compliant written offer valid at least three years. A generic repository URL alone is insufficient. Assess separate-work boundaries and commercial alternatives with the owner. |
| Oracle Linux | [Oracle Linux agreement](https://www.oracle.com/downloads/licenses/oracle-linux-license.html) and included RPM-specific terms govern respective content. | Capture all RPM NEVRAs per layer, source RPMs and matching notices, including packages superseded during hardening. Review branding, support and access terms separately. |
| Nginx 1.30.9 stable Alpine | [Upstream binary license](https://nginx.org/LICENSE) requires copyright, conditions and disclaimer reproduction. [Alpine package index](https://pkgs.alpinelinux.org/packages) identifies component licenses. | Include applicable Nginx license, third-party modules and linked library texts. Obtain matching BusyBox source/config and Alpine build recipes, preserve zlib notices. Verify historical base versions too. |
| Ubuntu Jammy and Eclipse Temurin 21 | [Canonical policy](https://ubuntu.com/legal/intellectual-property-policy) covers marks and modified redistribution. [OpenJDK 21 license](https://github.com/openjdk/jdk21u/blob/master/LICENSE) describes GPLv2 and the designated Classpath exception. | Inventory all Ubuntu binary/source versions, copyright files and applicable source. Retain Temurin legal files, exact corresponding JRE sources, patches and build provenance. The linking exception has a specific scope. Confirm additional Temurin components and branding. |
| Application Java archive | Read the embedded JAR directly. [103 nested filenames and discovered notices](../07-ship/RC1_JAVA_NOTICES.tsv) include Connector/J 26.10.0, Boot 4.0.10 and Tomcat 11.0.30. 14 require upstream notice lookup under this path search. | Extract and check actual texts, Maven coordinates, transitive sources and bundled assets. Preserve [Apache 2.0 notices and modification requirements](https://www.apache.org/licenses/LICENSE-2.0), resolve LGPL/MPL or dual-license options for Hibernate and logging, review Connector/J LICENSE and exact exception applicability independently of the server. [Legacy MySQL exception](https://www.mysql.com/about/legal/licensing/foss-exception/) is deprecated. |

Before owner publication, store a complete version-specific notice bundle and corresponding-source map including file hashes, source access, review result and redistribution basis for each layer and nested dependency. This inventory identifies outstanding work. Registry pull access and CI scan outcomes confer no distribution clearance. No external upload occurred.
