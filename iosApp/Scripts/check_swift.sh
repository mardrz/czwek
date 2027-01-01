#!/bin/bash
# SPDX-FileCopyrightText: Marcin Drzewiecki
#
# SPDX-License-Identifier: GPL-3.0-or-later

# Checks the syntax of all Swift files with Docker, for machines without Xcode. It does not know
# SwiftUI or sharedKit, so it finds neither unknown names nor wrong types.
cd "$(dirname "$0")/.." || exit 1
find . -name '*.swift' -print0 | xargs -0 docker run --rm --memory 2g --network none \
	-v "$PWD:/src:ro" -w /src swift:latest swiftc -parse -swift-version 5
