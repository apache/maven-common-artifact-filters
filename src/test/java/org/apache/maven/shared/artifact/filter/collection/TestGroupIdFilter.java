/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.maven.shared.artifact.filter.collection;

import java.util.HashSet;
import java.util.Set;

import org.apache.maven.artifact.Artifact;
import org.apache.maven.plugin.testing.ArtifactStubFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TestCases for GroupIdFilter
 */
class TestGroupIdFilter extends AbstractArtifactFeatureFilterTest {

    @BeforeEach
    void setUp() throws Exception {
        filterClass = GroupIdFilter.class;
        ArtifactStubFactory factory = new ArtifactStubFactory(null, false);
        artifacts = factory.getGroupIdArtifacts();
    }

    @Override
    @Test
    public void checkParsing() throws Exception {
        parsing();
    }

    @Override
    @Test
    public void checkFiltering() throws Exception {
        Set<Artifact> result = filtering();
        for (Artifact artifact : result) {
            assertTrue(
                    artifact.getGroupId().equals("one") || artifact.getGroupId().equals("two"));
        }
    }

    @Override
    @Test
    public void checkFiltering2() throws Exception {
        Set<Artifact> result = filtering2();
        for (Artifact artifact : result) {
            assertTrue(
                    artifact.getGroupId().equals("two") || artifact.getGroupId().equals("four"));
        }
    }

    @Override
    @Test
    public void checkFiltering3() throws Exception {
        filtering3();
    }

    @Test
    void chckFiltering4() throws Exception {
        // include o* from groupIds one,two should leave one
        Set<Artifact> result = filtering();
        assertEquals(1, result.size());
        GroupIdFilter filter = new GroupIdFilter("o", null);
        result = filter.filter(result);
        for (Artifact artifact : result) {
            assertEquals("one", artifact.getGroupId());
        }

        // exclude on* from groupIds one,two should leave two
        result = filtering();
        assertEquals(1, result.size());
        filter = new GroupIdFilter(null, "on");
        result = filter.filter(result);
        for (Artifact artifact : result) {
            assertEquals("two", artifact.getGroupId());
        }
    }

    @Test
    void clearIncludesPreservesExcludes() {
        Set<Artifact> expected = new GroupIdFilter(null, "one").filter(artifacts);
        GroupIdFilter filter = new GroupIdFilter("one,two", "one");
        filter.setIncludes("");
        assertEquals(expected, filter.filter(artifacts));

        filter.setIncludes("two");
        filter.setIncludes(null);
        assertEquals(expected, filter.filter(artifacts));
    }

    @Test
    void clearExcludesPreservesIncludes() {
        Set<Artifact> expected = new GroupIdFilter("one,two", null).filter(artifacts);
        GroupIdFilter filter = new GroupIdFilter("one,two", "one");
        filter.setExcludes("");
        assertEquals(expected, filter.filter(artifacts));

        filter.setExcludes("two");
        filter.setExcludes(null);
        assertEquals(expected, filter.filter(artifacts));
    }

    @Test
    void checkMultipleInclude() throws Exception {
        ArtifactsFilter filter = new GroupIdFilter("one,two", null);

        assertEquals(4, artifacts.size());

        Set<Artifact> result = filter.filter(artifacts);

        assertEquals(2, result.size());
    }

    @Test
    void checkMultipleExclude() throws Exception {
        ArtifactsFilter filter = new GroupIdFilter(null, "one,two");

        assertEquals(4, artifacts.size());

        Set<Artifact> result = filter.filter(artifacts);

        assertEquals(2, result.size());
    }

    @Test
    void exactMatchIgnoresLongerGroupIds() throws Exception {
        ArtifactStubFactory factory = new ArtifactStubFactory(null, false);
        Set<Artifact> artifacts = new HashSet<>();
        artifacts.add(factory.createArtifact("org.example", "a", "1.0"));
        artifacts.add(factory.createArtifact("org.example.foo", "b", "1.0"));

        assertEquals(2, new GroupIdFilter("org.example", null).filter(artifacts).size());

        Set<Artifact> included = new GroupIdFilter("org.example", null, true).filter(artifacts);
        assertEquals(1, included.size());
        assertEquals("org.example", included.iterator().next().getGroupId());

        Set<Artifact> remaining = new GroupIdFilter(null, "org.example", true).filter(artifacts);
        assertEquals(1, remaining.size());
        assertEquals("org.example.foo", remaining.iterator().next().getGroupId());
    }
}
