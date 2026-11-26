#
# Copyright (c) 2025 PANTHEON.tech, s.r.o. and others.  All rights reserved.
#
# This program and the accompanying materials are made available under the
# terms of the Eclipse Public License v1.0 which accompanies this distribution,
# and is available at http://www.eclipse.org/legal/epl-v10.html
#

import pytest
from utils.shell import shell

YANGMODELS_REPO = "https://github.com/YangModels/yang"
# Paths within YANGMODELS_REPO that the tests below actually reference.
# Everything else in that repo (e.g. "vendor", several GB on its own) is
# skipped by the sparse-checkout below - add a path here if a test needs
# something not already covered by one of these prefixes.
MODEL_PATHS = ("standard",)


OPENCONFIG_REPO = "https://github.com/openconfig/public"
OPENCONFIG_REPO_COMMIT_TAG = "v5.3.0"


@pytest.fixture(scope='session')
def fixture_models_repos():
    shell("echo Hello from custom PyTest change.")
    shell(("rm -rf target src", "mkdir -p ./src/main/yang"))

    # Only "standard" is used by any test, and it's a small fraction of
    # the full repo (the "vendor" directory alone is several GB). Fetch
    # it with a partial+shallow clone and sparse-checkout it down to just
    # that directory instead of pulling the whole repo.
    shell(
        f"git clone --no-checkout --depth 1 --filter=blob:none {YANGMODELS_REPO}",
        cwd="./src/main/",
    )
    shell(
        (
            "git sparse-checkout init --cone",
            f"git sparse-checkout set {' '.join(MODEL_PATHS)}",
            "git checkout",
            # sparse-checkout excludes "experimental", but the openconfig
            # clone below needs it as a landing directory.
            "mkdir -p experimental",
        ),
        cwd="./src/main/yang",
    )
    shell(
        tuple(f"git submodule update --init --recursive {path}" for path in MODEL_PATHS),
        cwd="./src/main/yang",
    )
    # Remove upstream files that are not valid YANG, so they do not hide
    # real parser problems in the rest of the models:
    # - ietf-template: an RFC authoring template full of placeholders such
    #   as "revision date-revision".
    # - ietf-connectionless-oam (RFC 8532) puts a schema mount point on an
    #   "anydata", which RFC 8528 section 3.1 does not allow. The -methods
    #   module is the only one importing it, so it goes too.
    shell(
        (
            "rm -fv ietf-template.yang ietf-template@*.yang",
            "rm -fv ietf-connectionless-oam.yang ietf-connectionless-oam@*.yang",
            "rm -fv ietf-connectionless-oam-methods.yang ietf-connectionless-oam-methods@*.yang",
        ),
        cwd="./src/main/yang/standard/ietf/RFC",
    )
    # - BBF TR-383 Amendment 10 merged the bbf-l2-forwarding submodules into
    #   the module itself but left the old submodule files behind. They
    #   still claim to belong to bbf-l2-forwarding, which no longer
    #   includes them.
    shell(
        tuple(
            f"rm -fv bbf-l2-forwarding-{name}.yang"
            for name in (
                "base",
                "flooding-policies",
                "forwarders",
                "forwarding-databases",
                "mac-learning",
                "mac-learning-control",
                "split-horizon-profiles",
            )
        ),
        cwd="./src/main/yang/standard/bbf/standard/networking",
    )
    # - BBF TR-385 Issue 3 Amendment 1 did the same to bbf-xponani and
    #   bbf-xpongemtcont: the modules no longer include these submodules,
    #   but their files remain and still claim to belong to them.
    shell(
        tuple(
            f"rm -fv {name}.yang"
            for name in (
                "bbf-xponani-ani-body",
                "bbf-xponani-base",
                "bbf-xponani-v-enet-body",
                "bbf-xpongemtcont-base",
                "bbf-xpongemtcont-gemport-body",
                "bbf-xpongemtcont-tcont-body",
                "bbf-xpongemtcont-traffic-descriptor-profile-body",
            )
        ),
        cwd="./src/main/yang/standard/bbf/standard/interface",
    )

    shell(
        (
            "rm -rf openconfig",
            f"git clone {OPENCONFIG_REPO}",
            "mv -v public openconfig",
        ),
        cwd="./src/main/yang/experimental",
    )
    shell(
        f"git checkout -b ytest {OPENCONFIG_REPO_COMMIT_TAG}",
        cwd="./src/main/yang/experimental/openconfig",
    )
