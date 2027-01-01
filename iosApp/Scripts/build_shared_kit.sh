#!/bin/bash
# SPDX-FileCopyrightText: Marcin Drzewiecki
#
# SPDX-License-Identifier: GPL-3.0-or-later

# Build phase of the app target: builds sharedKit for the current configuration and platform into
# shared/build/xcode-frameworks. With SHARED_KIT_PREBUILT=YES it expects the framework in
# SHARED_KIT_DIR already, as on the CI server.
set -e
if [ "$SHARED_KIT_PREBUILT" = "YES" ]; then
	test -d "$SHARED_KIT_DIR/sharedKit.framework" && exit 0
	echo "error: no sharedKit.framework in $SHARED_KIT_DIR"
	exit 1
fi
cd "$SRCROOT/.."
./gradlew :shared:embedAndSignAppleFrameworkForXcode
